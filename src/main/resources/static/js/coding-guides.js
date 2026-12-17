const CODING_GUIDES = {
    "two-sum": {
        en: "Find two different numbers in the array whose sum equals target, and return their index positions (smaller index first).",
        hinglish: "Array me se aise 2 alag numbers dhundho jinka sum 'target' ke barabar ho, aur unke index positions return karo.",
        analogy: "Like picking 2 items in a shop whose prices add up to your exact gift voucher.",
        hints: [
            "Brute force checks every pair (i, j) in O(n^2). Can you avoid the inner loop?",
            "As you scan each number x, you already know what partner you need: need = target - x.",
            "Store each visited number and its index in a HashMap/dict so you can check if 'need' was seen before in O(1)."
        ]
    },
    "valid-parentheses": {
        en: "Check if every opening bracket (, {, [ is closed by the same type of bracket in the exact reverse order.",
        hinglish: "Check karo ki har open bracket (, {, [ sahi type ke close bracket se aur sahi order me band ho rha hai ya nahi.",
        analogy: "Like nesting boxes: the last box you opened must be the first box you close.",
        hints: [
            "The most recently opened bracket must be closed first — that's LIFO order.",
            "Use a Stack: push opening brackets onto it.",
            "When you see a closing bracket, check if the stack is non-empty and its top matches; at the end, the stack must be empty."
        ]
    },
    "best-time-to-buy-and-sell-stock": {
        en: "Pick one earlier day to buy and one later day to sell to get the maximum possible profit (or 0 if prices only drop).",
        hinglish: "Ek pehle wale din stock kharido aur baad wale kisi din becho taaki maximum profit mile (agar profit na ho toh 0 return karo).",
        analogy: "You can't sell before you buy — track the cheapest price seen so far as you walk forward in time.",
        hints: [
            "If you sell on day i, the best day to have bought is the minimum price from day 0 to day i-1.",
            "Keep two variables: minPriceSoFar and maxProfit.",
            "At each price p: update minPriceSoFar = min(minPriceSoFar, p) and maxProfit = max(maxProfit, p - minPriceSoFar)."
        ]
    },
    "maximum-subarray": {
        en: "Find a continuous slice (subarray) of at least 1 number that has the largest possible sum, and return that sum.",
        hinglish: "Array ka ek lagatar (contiguous) hissa dhundho jiska sum sabse zyada ho, aur wo maximum sum return karo.",
        analogy: "Walking day by day collecting coins/debts: if your running bag turns negative, drop it and start fresh from the next number.",
        hints: [
            "A subarray must be contiguous — you cannot skip elements in between.",
            "Use Kadane's Algorithm: at each index, decide whether to extend the previous subarray or start fresh at nums[i].",
            "currSum = max(nums[i], currSum + nums[i]); bestSum = max(bestSum, currSum). Initialize both with nums[0] (handles all-negative arrays!)."
        ]
    },
    "binary-search": {
        en: "Because the array is already sorted, find the index of target without checking every element one by one (return -1 if missing).",
        hinglish: "Array pehle se sorted hai — bina har element check kiye target ka index dhundho (nahi mile toh -1 return karo).",
        analogy: "Like looking up a word in a dictionary: open the middle page, then throw away the half where the word can't be.",
        hints: [
            "Keep two pointers: left = 0 and right = n - 1.",
            "Check mid = left + (right - left) / 2. If nums[mid] == target, return mid.",
            "If nums[mid] < target, search the right half (left = mid + 1); otherwise search the left half (right = mid - 1)."
        ]
    },
    "contains-duplicate": {
        en: "Return true if any number appears 2 or more times in the array, otherwise return false.",
        hinglish: "Agar array me koi bhi number 2 ya zyada baar aaya hai toh true return karo, warna false.",
        analogy: "Like checking attendance: if you call a name and they're already marked present, there's a duplicate.",
        hints: [
            "Sorting puts duplicates next to each other in O(n log n), or you can do it in O(n) with extra space.",
            "Use a HashSet to remember numbers you have already seen.",
            "Before adding num to the HashSet, check if it's already in the set — if yes, return true immediately."
        ]
    },
    "valid-anagram": {
        en: "Check if string t can be formed by rearranging all the letters of string s (exact same letters with exact same counts).",
        hinglish: "Check karo ki kya string t ke letters ko rearrange karke string s ban sakta hai (har letter ki ginti barabar honi chahiye).",
        analogy: "Like two Scrabble racks having the exact same tiles in different order.",
        hints: [
            "If s.length != t.length, they can never be anagrams — return false right away.",
            "Count the frequency of each of the 26 lowercase letters using an int[26] array.",
            "Increment counts for s, decrement for t, and check if all 26 counts end up at 0."
        ]
    },
    "climbing-stairs": {
        en: "You can climb 1 or 2 steps at a time. Count how many different ways exist to reach step n.",
        hinglish: "Ek baar me 1 ya 2 seedhi chadh sakte ho. Batao top (step n) tak pahunchne ke kitne alag tarike hain.",
        analogy: "To land on step n, your last jump was either from step n-1 (1 step) or step n-2 (2 steps).",
        hints: [
            "ways(1) = 1, ways(2) = 2, ways(3) = 3, ways(4) = 5 — notice a pattern?",
            "It's the Fibonacci sequence: ways(n) = ways(n - 1) + ways(n - 2).",
            "Use a simple loop with two variables (prev1, prev2) instead of plain recursion so it runs in O(n) time."
        ]
    },
    "move-zeroes": {
        en: "Shift all 0s to the end of the array while keeping all non-zero numbers in their original order, modifying the array in-place.",
        hinglish: "Saare 0 ko array ke last me bhejo, bina baaki non-zero numbers ka order bigade (same array me change karna hai).",
        analogy: "Like sliding empty chairs to the back of a row while keeping everyone else in the same order.",
        hints: [
            "Use a write pointer (pos = 0) that tracks where the next non-zero element should go.",
            "Scan the array: whenever nums[i] != 0, place it at nums[pos] (or swap nums[i] with nums[pos]) and increment pos.",
            "If you didn't swap, fill remaining indices from pos to n-1 with 0."
        ]
    },
    "palindrome-number": {
        en: "Check whether an integer reads the exact same forward and backward (e.g., 121 is true, -121 and 10 are false).",
        hinglish: "Check karo ki number aage aur peeche se padhne me same hai ya nahi (jaise 121 true hai, -121 aur 10 false).",
        analogy: "Like a mirror number — negative numbers have '-' at the front so they can never match.",
        hints: [
            "If x < 0, immediately return false.",
            "Extract digits from the right using x % 10 and build the reversed number: rev = rev * 10 + (x % 10).",
            "Watch out for integer overflow if reversing the whole number, or use long for rev."
        ]
    },
    "valid-palindrome": {
        en: "Ignore spaces, punctuation, and letter case — check if the remaining letters and digits read the same forward and backward.",
        hinglish: "Spaces, symbols aur capital/small letters ignore karo — check karo ki baaki letters/digits aage-peeche se same hain ya nahi.",
        analogy: "Strip everything except A-Z and 0-9, lowercase it, then compare from both ends.",
        hints: [
            "Use two pointers: left = 0 and right = s.length() - 1.",
            "Skip any character that isn't alphanumeric (Character.isLetterOrDigit / isalnum).",
            "Compare lowercase characters at left and right; if they differ, return false."
        ]
    },
    "longest-substring-without-repeating-characters": {
        en: "Find the length of the longest continuous part of the string where every character is unique (no repeats).",
        hinglish: "String ka sabse lamba lagatar hissa (substring) dhundho jisme koi bhi character repeat na ho, aur uski length batao.",
        analogy: "Like a stretching caterpillar window: expand right, and if you hit a duplicate letter, shrink from the left until it's unique again.",
        hints: [
            "Use a Sliding Window [left .. right] with a HashSet or HashMap of characters in the current window.",
            "When s[right] is already in the window, move left forward and remove characters until s[right] is no longer repeated.",
            "Update maxLen = max(maxLen, right - left + 1) at each step."
        ]
    },
    "product-of-array-except-self": {
        en: "For every position i, compute the product of all numbers in the array except nums[i] — without using division (/).",
        hinglish: "Har position i ke liye baaki saare numbers ka multiply nikalo (nums[i] ko chhodkar) — bina division (/) use kiye.",
        analogy: "The product except index i equals (product of everything to its LEFT) × (product of everything to its RIGHT).",
        hints: [
            "Do a left-to-right pass storing prefix products in answer[i].",
            "Then do a right-to-left pass maintaining a running suffix product and multiplying it into answer[i].",
            "This runs in O(n) time and naturally handles zeroes without any division!"
        ]
    },
    "three-sum": {
        en: "Find all unique sets of 3 numbers in the array that add up to 0, without repeating the same triplet.",
        hinglish: "Array me se aise saare unique 3 numbers ke groups dhundho jinka sum 0 ho (duplicate triplets nahi hone chahiye).",
        analogy: "Fix one number a, then solve Two Sum for -a on the remaining sorted array!",
        hints: [
            "Sort the array first — sorting makes duplicate skipping and Two Pointers easy.",
            "Loop i from 0 to n-3 (skip if nums[i] == nums[i-1]). Use left = i+1 and right = n-1.",
            "When nums[i] + nums[left] + nums[right] == 0, record the triplet and skip duplicate left/right values."
        ]
    },
    "container-with-most-water": {
        en: "Pick two vertical lines so that together with the floor they hold the maximum area of water: width × min(height[L], height[R]).",
        hinglish: "Aisi 2 vertical lines chuno jo sabse zyada paani hold kar sakein. Paani ki capacity = (distance) × (dono me se choti line ki height).",
        analogy: "Water spills over the shorter wall, so keeping the taller wall and moving the shorter one inward is your only chance to improve.",
        hints: [
            "Start with the widest container: left = 0 and right = n - 1.",
            "Area = (right - left) * min(height[left], height[right]).",
            "Always move the pointer pointing to the shorter height inward (left++ or right--)."
        ]
    },
    "coin-change": {
        en: "Given coin values and a target amount, find the minimum number of coins needed to make that exact amount (or -1 if impossible).",
        hinglish: "Diye gaye coins se exact 'amount' banane ke liye kam se kam kitne coins lagenge? Agar banana impossible ho toh -1 return karo.",
        analogy: "Greedy (always picking the biggest coin) fails here (e.g., coins [1,3,4] for 6 -> 3+3=2 coins, not 4+1+1=3). Build answers from 0 up to amount!",
        hints: [
            "Use 1D Dynamic Programming: dp[a] = minimum coins needed to make amount a.",
            "Initialize dp[0] = 0 and all other dp[a] = amount + 1 (infinity).",
            "For each a from 1 to amount, try every coin <= a: dp[a] = min(dp[a], 1 + dp[a - coin])."
        ]
    },
    "house-robber": {
        en: "Pick houses to rob to maximize total money, with one rule: you cannot rob two houses that are right next to each other.",
        hinglish: "Houses se maximum paisa churao, bas ek rule hai: lagatar 2 padosi gharon (adjacent) ko ek saath nahi loot sakte.",
        analogy: "At house i, either skip it (keep best up to i-1) OR rob it (nums[i] + best up to i-2).",
        hints: [
            "Define dp[i] as max money from houses 0..i.",
            "Recurrence: dp[i] = max(dp[i-1], nums[i] + dp[i-2]).",
            "You only need two variables (prev2, prev1) for O(1) space!"
        ]
    },
    "search-in-rotated-sorted-array": {
        en: "A sorted array was shifted/rotated at some pivot. Find the index of target in O(log n) time (return -1 if not found).",
        hinglish: "Ek sorted array ko beech se ghumaya (rotate) gaya hai. Target ka index O(log n) time me dhundho (nahi mile toh -1).",
        analogy: "Even after rotating, whenever you cut the array at mid, AT LEAST ONE half (left or right) is still completely sorted!",
        hints: [
            "Use Binary Search (left = 0, right = n - 1).",
            "Check if the left half is sorted (nums[left] <= nums[mid]).",
            "If left half is sorted, check if target lies in [nums[left], nums[mid]]; otherwise it must be in the other half!"
        ]
    },
    "majority-element": {
        en: "Find the number that appears strictly more than n / 2 times in the array (guaranteed to exist).",
        hinglish: "Wo number dhundho jo array me aadhe se zyada baar (n / 2 se zyada) aata hai.",
        analogy: "Boyer-Moore Voting: pair off each majority vote with a different number and cancel both — the majority element still survives at the end!",
        hints: [
            "You can use a HashMap, or solve it in O(1) space with Boyer-Moore Voting.",
            "Maintain candidate and count = 0. When count == 0, set candidate = num.",
            "If num == candidate, count++; else count--. Return candidate."
        ]
    },
    "trapping-rain-water": {
        en: "Given bar heights, calculate how many total units of rainwater get trapped between the bars after rain.",
        hinglish: "Bars ki height di gayi hai — barish ke baad un bars ke beech me total kitna paani bhar jayega, wo count nikalo.",
        analogy: "Water above bar i depends on the tallest wall to its left and tallest wall to its right: min(leftMax, rightMax) - height[i].",
        hints: [
            "At any index i, trapped water = max(0, min(leftMax[i], rightMax[i]) - height[i]).",
            "Precompute prefix leftMax[] and suffix rightMax[] arrays in O(n) — simple and clean!",
            "Or optimize to O(1) space with Two Pointers (left, right) advancing the side with the smaller max."
        ]
    },
    "missing-number": {
        en: "An array of length n has numbers from 0 to n with exactly 1 missing. Find and return that missing number.",
        hinglish: "0 se n tak ke numbers me se ek number array se gayab hai — us missing number ko dhundh kar return karo.",
        analogy: "If 5 people should have tokens 0..4 and only 4 show up, subtract the sum of present tokens from 0+1+2+3+4!",
        hints: [
            "Expected sum of 0..n is n * (n + 1) / 2.",
            "Subtract the sum of all elements in nums from expectedSum.",
            "You can also XOR all indices 0..n with all values in nums — duplicates cancel out!"
        ]
    },
    "single-number": {
        en: "Every number in the array appears twice except one unique number. Find that unique number in O(n) time and O(1) space.",
        hinglish: "Array me har number 2 baar aaya hai sirf ek number ko chhodkar. Wo akela number O(n) time aur O(1) space me dhundho.",
        analogy: "Pairs cancel each other out when XORed: x ^ x = 0 and x ^ 0 = x.",
        hints: [
            "Don't use a HashMap — the problem asks for O(1) extra space.",
            "Remember XOR properties: a ^ a = 0 and a ^ 0 = a.",
            "Initialize ans = 0 and XOR every element into ans; the remaining value is your answer!"
        ]
    },
    "jump-game": {
        en: "Each nums[i] tells the max steps you can jump forward from index i. Return true if you can reach the last index, else false.",
        hinglish: "Har index i par nums[i] batata hai ki wahan se max kitne steps aage kood sakte ho. Kya tum last index tak pahunch sakte ho?",
        analogy: "Like hopping across stones — keep track of the farthest stone you can reach so far.",
        hints: [
            "Track a variable maxReach = 0 as you scan i from 0 to n - 1.",
            "If at any index i, i > maxReach, you are stuck and can never reach i — return false.",
            "Update maxReach = max(maxReach, i + nums[i]); if the loop finishes (or maxReach >= n-1), return true."
        ]
    },
    "find-first-and-last-position-of-element-in-sorted-array": {
        en: "In a sorted array with duplicates, find both the first index and last index of target in O(log n) time (or [-1, -1]).",
        hinglish: "Sorted array me target ke shuru hone wala (first) aur khatam hone wala (last) index O(log n) me dhundho.",
        analogy: "Run Binary Search twice: once biased left to find the first occurrence, and once biased right to find the last!",
        hints: [
            "A single standard Binary Search stops at any copy of target — you need the leftmost and rightmost copies.",
            "When nums[mid] == target, record ans = mid, then keep searching left (right = mid - 1) for first index.",
            "Do a second Binary Search where on nums[mid] == target you record ans = mid and keep searching right (left = mid + 1)."
        ]
    },
    "subarray-sum-equals-k": {
        en: "Count how many continuous subarrays add up to k (numbers can be negative, zero, or positive).",
        hinglish: "Batao array me aise kitne lagatar hisse (subarrays) hain jinka total sum k ke barabar hai.",
        analogy: "If your running prefix sum is S, and earlier you saw prefix sum (S - k) 2 times, there are 2 subarrays ending here with sum k!",
        hints: [
            "Sliding Window fails when negative numbers exist — use Prefix Sum + HashMap.",
            "Store how many times each prefixSum has appeared: map.put(0, 1) initially.",
            "At each num: sum += num; count += map.getOrDefault(sum - k, 0); map.put(sum, map.getOrDefault(sum, 0) + 1)."
        ]
    },
    "merge-sorted-array": {
        en: "Combine two already-sorted arrays into nums1 in sorted order without creating a separate final array.",
        hinglish: "Do sorted arrays ko milakar nums1 ke andar hi sorted order me store karo (bina extra result array banaye).",
        analogy: "Fill nums1 from the BACK (index m+n-1) with the larger element from nums1 or nums2 so you never overwrite unread elements!",
        hints: [
            "If you merge from the front, you overwrite elements in nums1.",
            "Use 3 pointers starting from the end: p1 = m - 1, p2 = n - 1, write = m + n - 1.",
            "Pick the larger of nums1[p1] and nums2[p2], place at nums1[write--], and copy any remaining nums2 elements."
        ]
    },
    "sort-colors": {
        en: "Rearrange an array containing only 0s, 1s, and 2s in-place so all 0s come first, then 1s, then 2s — in one pass.",
        hinglish: "Sirf 0, 1 aur 2 wale array ko bina sort() function ke ek hi pass me 0, fir 1, fir 2 ke order me arrange karo.",
        analogy: "Dutch National Flag: throw 0s to the left boundary (low) and 2s to the right boundary (high), leaving 1s in the middle.",
        hints: [
            "Use 3 pointers: low = 0, mid = 0, high = n - 1.",
            "If nums[mid] == 0: swap(low++, mid++). If nums[mid] == 1: mid++.",
            "If nums[mid] == 2: swap(mid, high--) — do NOT increment mid here because the swapped element hasn't been checked yet!"
        ]
    },
    "find-peak-element": {
        en: "Find the index of any element that is strictly larger than both its left and right neighbors in O(log n) time.",
        hinglish: "Array me kisi bhi aise element ka index dhundho jo apne left aur right dono padosi se bada ho (O(log n) me).",
        analogy: "If you're standing on an upward slope (nums[mid] < nums[mid+1]), walking uphill (right) is guaranteed to hit a peak!",
        hints: [
            "Use Binary Search: left = 0, right = n - 1.",
            "Compare nums[mid] with nums[mid + 1].",
            "If nums[mid] < nums[mid + 1], a peak must exist on the right (left = mid + 1); else on the left/mid (right = mid)."
        ]
    },
    "minimum-path-sum": {
        en: "Travel from top-left to bottom-right of a number grid moving only Right or Down, minimizing the sum of visited cells.",
        hinglish: "Grid ke top-left se bottom-right tak jao (sirf Right ya Down ja sakte ho) aise ki raste ke numbers ka sum minimum ho.",
        analogy: "To reach cell (i, j) cheaply, you either came from above (i-1, j) or from the left (i, j-1) — pick whichever was cheaper!",
        hints: [
            "Classic 2D Dynamic Programming: dp[i][j] = grid[i][j] + min(dp[i-1][j], dp[i][j-1]).",
            "First row can only come from the left; first column can only come from above.",
            "Answer is dp[m-1][n-1]."
        ]
    },
    "longest-common-subsequence": {
        en: "Find the length of the longest sequence of characters that appears in the same left-to-right order in both strings (characters need not be adjacent).",
        hinglish: "Dono strings me aise sabse lambe common characters ki length batao jo dono me same order me aate hon (lagatar hona zaroori nahi).",
        analogy: "Compare last characters: if they match, add 1 + LCS of remaining; if not, drop 1 char from either string and take the max.",
        hints: [
            "Use a 2D DP table dp[i][j] = LCS length of text1[0..i-1] and text2[0..j-1].",
            "If text1[i-1] == text2[j-1]: dp[i][j] = 1 + dp[i-1][j-1].",
            "Else: dp[i][j] = max(dp[i-1][j], dp[i][j-1]). Return dp[m][n]."
        ]
    }
};

