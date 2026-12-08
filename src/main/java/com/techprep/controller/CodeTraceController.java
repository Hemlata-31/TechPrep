package com.techprep.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
@RequestMapping("/api/visualizer")
@RequiredArgsConstructor
public class CodeTraceController {

    private static final String JUDGE0_URL = "https://ce.judge0.com/submissions?base64_encoded=false&wait=true";
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/trace")
    public ResponseEntity<Map<String, Object>> tracePythonCode(@RequestBody TraceRequest request) {
        String userCode = request.getCode() != null ? request.getCode() : "";
        if (userCode.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Code cannot be empty."));
        }

        String wrapper = buildPythonTracerWrapper(userCode);

        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("source_code", wrapper);
            payload.put("language_id", 100); // Python 3.12.5 on Judge0 CE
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

            // Parse the final JSON marker emitted by our tracer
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

    private String buildPythonTracerWrapper(String userCode) {
        String b64 = Base64.getEncoder().encodeToString(userCode.getBytes(java.nio.charset.StandardCharsets.UTF_8));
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

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class TraceRequest {
        private String code;
        private String stdin;
    }
}

