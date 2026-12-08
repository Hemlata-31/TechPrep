package com.techprep.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/visualizer")
@RequiredArgsConstructor
public class CodeTraceController {

    private static final String JUDGE0_URL = "https://ce.judge0.com/submissions?base64_encoded=false&wait=true";
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/trace")
    public ResponseEntity<Map<String, Object>> traceCode(@RequestBody TraceRequest request) {
        String userCode = request.getCode() != null ? request.getCode() : "";
        String lang = request.getLanguage() != null ? request.getLanguage().toUpperCase() : "PYTHON";
        if (userCode.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Code cannot be empty."));
        }

        String sourceToRun;
        int languageId;
        switch (lang) {
            case "JAVA":
                languageId = 91;
                sourceToRun = buildJavaTracerWrapper(userCode);
                break;
            case "CPP":
                languageId = 105;
                sourceToRun = buildCppTracerWrapper(userCode);
                break;
            case "PYTHON":
            default:
                languageId = 100;
                sourceToRun = buildPythonTracerWrapper(userCode);
                break;
        }

        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("source_code", sourceToRun);
            payload.put("language_id", languageId);
            payload.put("stdin", request.getStdin() != null ? request.getStdin() : "");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            ResponseEntity<String> resp = restTemplate.postForEntity(
                    JUDGE0_URL, new HttpEntity<>(payload, headers), String.class);

            JsonNode root = objectMapper.readTree(resp.getBody());
            int statusId = root.path("status").path("id").asInt(0);
            String stdout = root.path("stdout").isNull() ? "" : root.path("stdout").asText("");
            String stderr = root.path("stderr").isNull() ? "" : root.path("stderr").asText("");

            if (statusId == 6) {
                return ResponseEntity.ok(Map.of("error", root.path("compile_output").asText("Syntax/Compile Error")));
            }

            int markerIdx = stdout.lastIndexOf("__TRACE_JSON__");
            if (markerIdx == -1) {
                String errMsg = !stderr.isBlank() ? stderr : "Execution failed (status " + statusId + ").";
                return ResponseEntity.ok(Map.of("error", errMsg));
            }

            String jsonPart = stdout.substring(markerIdx + "__TRACE_JSON__".length()).trim();
            @SuppressWarnings("unchecked")
            Map<String, Object> parsed = objectMapper.readValue(jsonPart, Map.class);
            return ResponseEntity.ok(parsed);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("error", "Tracer service unavailable: " + e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    // PYTHON TRACER (sys.settrace)
    // ─────────────────────────────────────────────
    private String buildPythonTracerWrapper(String userCode) {
        String b64 = Base64.getEncoder().encodeToString(userCode.getBytes(StandardCharsets.UTF_8));
        return """
                import sys, io, json, base64

                _user_src = base64.b64decode("%s").decode("utf-8")
                _steps = []
                _buf = io.StringIO()
                _MAX_STEPS = 200
                _truncated = False

                def _safe_val(v, depth=0):
                    if depth > 2:
                        return repr(v)
                    if v is None or isinstance(v, (bool, int, float, str)):
                        return v
                    if isinstance(v, (list, tuple)):
                        return [_safe_val(x, depth + 1) for x in v[:20]]
                    if isinstance(v, dict):
                        out = {}
                        for k, val in list(v.items())[:15]:
                            out[str(k)] = _safe_val(val, depth + 1)
                        return out
                    if isinstance(v, set):
                        return sorted([_safe_val(x, depth + 1) for x in list(v)[:15]], key=str)
                    return repr(v)

                def _snapshot_frames(frame):
                    frames = []
                    f = frame
                    while f is not None:
                        if f.f_code.co_filename == "<user_code>":
                            locs = {}
                            for k, v in f.f_locals.items():
                                if k.startswith("__") or callable(v) or isinstance(v, type(sys)):
                                    continue
                                locs[k] = _safe_val(v)
                            name = "<global>" if f.f_code.co_name == "<module>" else f.f_code.co_name
                            frames.append({"name": name, "line": f.f_lineno, "locals": locs})
                        f = f.f_back
                    frames.reverse()
                    return frames

                def _tracer(frame, event, arg):
                    global _truncated
                    if frame.f_code.co_filename != "<user_code>":
                        return _tracer
                    if event in ("line", "return"):
                        if len(_steps) >= _MAX_STEPS:
                            _truncated = True
                            return None
                        _steps.append({
                            "line": frame.f_lineno,
                            "event": event,
                            "frames": _snapshot_frames(frame),
                            "stdout": _buf.getvalue()
                        })
                    return _tracer

                _err = None
                _old_out = sys.stdout
                sys.stdout = _buf
                try:
                    _compiled = compile(_user_src, "<user_code>", "exec")
                    _glb = {"__name__": "__main__"}
                    sys.settrace(_tracer)
                    exec(_compiled, _glb)
                except Exception as _e:
                    _err = f"{type(_e).__name__}: {_e}"
                finally:
                    sys.settrace(None)
                    sys.stdout = _old_out

                print("__TRACE_JSON__" + json.dumps({
                    "steps": _steps,
                    "truncated": _truncated,
                    "error": _err
                }))
                """.formatted(b64);
    }

    // ─────────────────────────────────────────────
    // JAVA TRACER (Statement-level instrumentation)
    // ─────────────────────────────────────────────
    private String buildJavaTracerWrapper(String userCode) {
        String[] lines = userCode.replace("\r\n", "\n").split("\n", -1);
        StringBuilder out = new StringBuilder();
        if (!userCode.contains("import java.util.")) out.append("import java.util.*;\n");
        if (!userCode.contains("import java.io.")) out.append("import java.io.*;\n");

        Deque<List<String>> scopeVars = new ArrayDeque<>();
        scopeVars.push(new ArrayList<>());

        boolean insideMain = false;
        int mainBraceDepth = 0;
        int braceDepth = 0;

        Pattern declPattern = Pattern.compile("^(?:int|long|double|float|boolean|char|String|int\\[\\])\\s+([a-zA-Z_][a-zA-Z0-9_]*)\\s*(?:=|;)");
        Pattern forInitPattern = Pattern.compile("^for\\s*\\(\\s*(?:int|long)\\s+([a-zA-Z_][a-zA-Z0-9_]*)\\s*=");

        for (int idx = 0; idx < lines.length; idx++) {
            int lineNum = idx + 1;
            String raw = lines[idx];
            String trimmed = raw.trim();

            if (!insideMain && trimmed.contains("static void main")) {
                out.append(raw).append("\n");
                if (trimmed.endsWith("{")) {
                    insideMain = true;
                    braceDepth++;
                    mainBraceDepth = braceDepth;
                    scopeVars.push(new ArrayList<>());
                    out.append("        _T.init();\n");
                }
                continue;
            }

            if (insideMain && trimmed.equals("}") && braceDepth == mainBraceDepth) {
                out.append("        _T.flush();\n");
                out.append(raw).append("\n");
                insideMain = false;
                braceDepth--;
                scopeVars.pop();
                continue;
            }

            int opens = countChar(trimmed, '{');
            int closes = countChar(trimmed, '}');

            if (trimmed.startsWith("return ") && insideMain) {
                out.append("        _T.flush();\n");
                out.append(raw).append("\n");
                continue;
            }

            Matcher fm = forInitPattern.matcher(trimmed);
            if (insideMain && fm.find() && opens > 0) {
                out.append(raw).append("\n");
                braceDepth += opens;
                List<String> loopScope = new ArrayList<>();
                loopScope.add(fm.group(1));
                scopeVars.push(loopScope);
                out.append(buildJavaSnapCall(lineNum, scopeVars));
                braceDepth -= closes;
                if (closes > 0) scopeVars.pop();
                continue;
            }

            out.append(raw).append("\n");

            if (opens > 0) {
                for (int k = 0; k < opens; k++) {
                    braceDepth++;
                    scopeVars.push(new ArrayList<>());
                }
            }

            if (insideMain && !trimmed.isEmpty() && !trimmed.startsWith("//") && !trimmed.startsWith("/*")) {
                Matcher dm = declPattern.matcher(trimmed);
                if (dm.find()) {
                    scopeVars.peek().add(dm.group(1));
                }
                if (trimmed.endsWith(";") && !trimmed.startsWith("import ") && !trimmed.startsWith("package ")
                        && !trimmed.startsWith("for") && !trimmed.startsWith("while") && !trimmed.startsWith("break")
                        && !trimmed.startsWith("continue")) {
                    out.append(buildJavaSnapCall(lineNum, scopeVars));
                }
            }

            if (closes > 0) {
                for (int k = 0; k < closes; k++) {
                    braceDepth--;
                    if (scopeVars.size() > 1) scopeVars.pop();
                }
            }
        }

        out.append("\nclass _T {\n")
           .append("    static List<String> steps = new ArrayList<>();\n")
           .append("    static ByteArrayOutputStream baos = new ByteArrayOutputStream();\n")
           .append("    static PrintStream origOut = System.out;\n")
           .append("    static void init() { System.setOut(new PrintStream(baos)); }\n")
           .append("    static void snap(int line, Object... kv) {\n")
           .append("        if (steps.size() >= 200) return;\n")
           .append("        StringBuilder vars = new StringBuilder(\"{\");\n")
           .append("        for (int i = 0; i + 1 < kv.length; i += 2) {\n")
           .append("            if (i > 0) vars.append(\",\");\n")
           .append("            vars.append(\"\\\"\").append(kv[i]).append(\"\\\":\").append(valJson(kv[i+1]));\n")
           .append("        }\n")
           .append("        vars.append(\"}\");\n")
           .append("        String outStr = baos.toString();\n")
           .append("        steps.add(\"{\\\"line\\\":\" + line + \",\\\"event\\\":\\\"line\\\",\\\"frames\\\":[{\\\"name\\\":\\\"main\\\",\\\"line\\\":\" + line + \",\\\"locals\\\":\" + vars + \"}],\\\"stdout\\\":\" + strJson(outStr) + \"}\");\n")
           .append("    }\n")
           .append("    static void flush() {\n")
           .append("        System.setOut(origOut);\n")
           .append("        origOut.println(\"__TRACE_JSON__\" + \"{\\\"steps\\\":[\" + String.join(\",\", steps) + \"],\\\"truncated\\\":\" + (steps.size() >= 200) + \",\\\"error\\\":null}\");\n")
           .append("    }\n")
           .append("    static String valJson(Object o) {\n")
           .append("        if (o == null) return \"null\";\n")
           .append("        if (o instanceof Number || o instanceof Boolean) return o.toString();\n")
           .append("        if (o instanceof int[]) return Arrays.toString((int[]) o);\n")
           .append("        return strJson(String.valueOf(o));\n")
           .append("    }\n")
           .append("    static String strJson(String s) {\n")
           .append("        return \"\\\"\" + s.replace(\"\\\\\", \"\\\\\\\\\").replace(\"\\\"\", \"\\\\\\\"\").replace(\"\\r\", \"\").replace(\"\\n\", \"\\\\n\") + \"\\\"\";\n")
           .append("    }\n")
           .append("}\n");

        return out.toString();
    }

    private String buildJavaSnapCall(int lineNum, Deque<List<String>> scopeVars) {
        List<String> allVars = collectScopeVars(scopeVars);
        StringBuilder sb = new StringBuilder("        _T.snap(").append(lineNum);
        for (String v : allVars) {
            sb.append(", \"").append(v).append("\", ").append(v);
        }
        sb.append(");\n");
        return sb.toString();
    }

    // ─────────────────────────────────────────────
    // C++ TRACER (Statement-level instrumentation)
    // ─────────────────────────────────────────────
    private String buildCppTracerWrapper(String userCode) {
        String[] lines = userCode.replace("\r\n", "\n").split("\n", -1);
        StringBuilder out = new StringBuilder();
        out.append("#include <iostream>\n#include <sstream>\n#include <vector>\n#include <string>\n#include <algorithm>\n");

        out.append("""
                struct _Tracer {
                    std::vector<std::string> steps;
                    std::ostringstream buf;
                    std::streambuf* orig = nullptr;
                    void init() { orig = std::cout.rdbuf(buf.rdbuf()); }
                    static std::string esc(const std::string& s) {
                        std::string r = "\\"";
                        for (char c : s) {
                            if (c == '\\\\') r += "\\\\\\\\";
                            else if (c == '"') r += "\\\\\\"";
                            else if (c == '\\n') r += "\\\\n";
                            else if (c != '\\r') r += c;
                        }
                        r += "\\"";
                        return r;
                    }
                    static std::string vj(int x) { return std::to_string(x); }
                    static std::string vj(long long x) { return std::to_string(x); }
                    static std::string vj(double x) { return std::to_string(x); }
                    static std::string vj(bool x) { return x ? "true" : "false"; }
                    static std::string vj(char x) { return esc(std::string(1, x)); }
                    static std::string vj(const std::string& s) { return esc(s); }
                    static std::string vj(const std::vector<int>& v) {
                        std::string r = "[";
                        for (size_t i = 0; i < v.size() && i < 20; ++i) {
                            if (i) r += ",";
                            r += std::to_string(v[i]);
                        }
                        return r + "]";
                    }
                    void addStep(int line, const std::string& varsJson) {
                        if (steps.size() >= 200) return;
                        steps.push_back("{\\"line\\":" + std::to_string(line) + ",\\"event\\":\\"line\\",\\"frames\\":[{\\"name\\":\\"main\\",\\"line\\":" + std::to_string(line) + ",\\"locals\\":" + varsJson + "}],\\"stdout\\":" + esc(buf.str()) + "}");
                    }
                    void flush() {
                        if (orig) std::cout.rdbuf(orig);
                        std::cout << "__TRACE_JSON__" << "{\\"steps\\":[";
                        for (size_t i = 0; i < steps.size(); ++i) {
                            if (i) std::cout << ",";
                            std::cout << steps[i];
                        }
                        std::cout << "],\\"truncated\\":" << (steps.size() >= 200 ? "true" : "false") << ",\\"error\\":null}\\n";
                    }
                } _t;
                """);

        Deque<List<String>> scopeVars = new ArrayDeque<>();
        scopeVars.push(new ArrayList<>());

        boolean insideMain = false;
        int mainBraceDepth = 0;
        int braceDepth = 0;

        Pattern declPattern = Pattern.compile("^(?:int|long\\s+long|long|double|float|bool|char|string|std::string|vector<int>|std::vector<int>)\\s+([a-zA-Z_][a-zA-Z0-9_]*)\\s*(?:=|\\(|;|\\{)");
        Pattern forInitPattern = Pattern.compile("^for\\s*\\(\\s*(?:int|long|size_t)\\s+([a-zA-Z_][a-zA-Z0-9_]*)\\s*=");

        for (int idx = 0; idx < lines.length; idx++) {
            int lineNum = idx + 1;
            String raw = lines[idx];
            String trimmed = raw.trim();

            if (!insideMain && trimmed.matches(".*\\bint\\s+main\\s*\\(.*")) {
                out.append(raw).append("\n");
                if (trimmed.endsWith("{")) {
                    insideMain = true;
                    braceDepth++;
                    mainBraceDepth = braceDepth;
                    scopeVars.push(new ArrayList<>());
                    out.append("    _t.init();\n");
                }
                continue;
            }

            if (insideMain && trimmed.startsWith("return ") && braceDepth == mainBraceDepth) {
                out.append("    _t.flush();\n");
                out.append(raw).append("\n");
                continue;
            }

            int opens = countChar(trimmed, '{');
            int closes = countChar(trimmed, '}');

            Matcher fm = forInitPattern.matcher(trimmed);
            if (insideMain && fm.find() && opens > 0) {
                out.append(raw).append("\n");
                braceDepth += opens;
                List<String> loopScope = new ArrayList<>();
                loopScope.add(fm.group(1));
                scopeVars.push(loopScope);
                out.append(buildCppSnapCall(lineNum, scopeVars));
                braceDepth -= closes;
                if (closes > 0) scopeVars.pop();
                continue;
            }

            if (insideMain && trimmed.equals("}") && braceDepth == mainBraceDepth) {
                out.append("    _t.flush();\n");
                out.append(raw).append("\n");
                insideMain = false;
                braceDepth--;
                scopeVars.pop();
                continue;
            }

            out.append(raw).append("\n");

            if (opens > 0) {
                for (int k = 0; k < opens; k++) {
                    braceDepth++;
                    scopeVars.push(new ArrayList<>());
                }
            }

            if (insideMain && !trimmed.isEmpty() && !trimmed.startsWith("//") && !trimmed.startsWith("#")) {
                Matcher dm = declPattern.matcher(trimmed);
                if (dm.find()) {
                    scopeVars.peek().add(dm.group(1));
                }
                if (trimmed.endsWith(";") && !trimmed.startsWith("using ") && !trimmed.startsWith("for")
                        && !trimmed.startsWith("while") && !trimmed.startsWith("break") && !trimmed.startsWith("continue")) {
                    out.append(buildCppSnapCall(lineNum, scopeVars));
                }
            }

            if (closes > 0) {
                for (int k = 0; k < closes; k++) {
                    braceDepth--;
                    if (scopeVars.size() > 1) scopeVars.pop();
                }
            }
        }

        return out.toString();
    }

    private String buildCppSnapCall(int lineNum, Deque<List<String>> scopeVars) {
        List<String> allVars = collectScopeVars(scopeVars);
        if (allVars.isEmpty()) {
            return "    _t.addStep(" + lineNum + ", \"{}\");\n";
        }
        StringBuilder sb = new StringBuilder("    _t.addStep(").append(lineNum).append(", std::string(\"{\")");
        for (int i = 0; i < allVars.size(); i++) {
            String v = allVars.get(i);
            if (i > 0) sb.append(" + \",\"");
            sb.append(" + \"\\\"").append(v).append("\\\":\" + _Tracer::vj(").append(v).append(")");
        }
        sb.append(" + \"}\");\n");
        return sb.toString();
    }

    private List<String> collectScopeVars(Deque<List<String>> scopeVars) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        Iterator<List<String>> it = scopeVars.descendingIterator();
        while (it.hasNext()) {
            set.addAll(it.next());
        }
        return new ArrayList<>(set);
    }

    private int countChar(String s, char target) {
        int count = 0;
        boolean inStr = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' && (i == 0 || s.charAt(i - 1) != '\\')) inStr = !inStr;
            if (!inStr && c == target) count++;
        }
        return count;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class TraceRequest {
        private String language; // PYTHON, JAVA, CPP
        private String code;
        private String stdin;
    }
}
