package optional;

import util.Stack;
import util.ArrayStack;


public class BracketChecker {
    public static boolean isBalanced(String s) {
        Stack<Character> stack = new ArrayStack<>();

        for(char c : s.toCharArray())
        {
            if (c == '{' || c == '(' || c == '[') {
                stack.push(c);
            } else if (c == '}' || c == ')' || c == ']') {
                if (stack.isEmpty()) return false;
                char top = stack.pop();
                if (c == '}' && top != '{') {
                    return false;
                }
                if (c == ')' && top != '(') {
                    return false;
                }
                if (c == ']' && top != '[') {
                    return false;
                }
            }
        }
        return stack.isEmpty();
    }
    public static void main(String[] args) {
        String[] tests = {"}", "{()}{[]}", "[{}}", "{()[{}]}{}", "{(})", "([(]{)})"};
        boolean[] expected = {false, true, false, true, false, false};

        for (int i = 0; i < tests.length; i++) {
            boolean result = isBalanced(tests[i]);
            System.out.println("\"" + tests[i] + "\" -> " + result
                    + " (expected " + expected[i] + ") "
                    + (result == expected[i] ? "OK" : "MISMATCH"));
        }
    }

}
