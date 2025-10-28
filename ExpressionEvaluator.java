import java.util.*;

public class ExpressionEvaluator {

    // Token types
    enum TokenType {
        NUMBER, VARIABLE, PLUS, MINUS, MULT, DIV, POW, LPAREN, RPAREN, EOF
    }

    // Token class
    static class Token {
        TokenType type;
        String value;

        Token(TokenType type, String value) {
            this.type = type;
            this.value = value;
        }

        public String toString() {
            return type + (value != null ? "(" + value + ")" : "");
        }
    }

    // Lexer: Converts a string into tokens
    static class Lexer {
        private final String input;
        private int pos = 0;

        Lexer(String input) {
            this.input = input.replaceAll("\\s+", "");
        }

        private char peek() {
            return pos < input.length() ? input.charAt(pos) : '\0';
        }

        private void advance() {
            pos++;
        }

        Token nextToken() {
            while (pos < input.length()) {
                char c = peek();

                if (Character.isDigit(c)) return number();
                if (Character.isLetter(c)) return variable();
                switch (c) {
                    case '+': advance(); return new Token(TokenType.PLUS, "+");
                    case '-': advance(); return new Token(TokenType.MINUS, "-");
                    case '*': advance(); return new Token(TokenType.MULT, "*");
                    case '/': advance(); return new Token(TokenType.DIV, "/");
                    case '^': advance(); return new Token(TokenType.POW, "^");
                    case '(': advance(); return new Token(TokenType.LPAREN, "(");
                    case ')': advance(); return new Token(TokenType.RPAREN, ")");
                    default: throw new RuntimeException("Unexpected character: " + c);
                }
            }
            return new Token(TokenType.EOF, null);
        }

        private Token number() {
            StringBuilder sb = new StringBuilder();
            while (Character.isDigit(peek()) || peek() == '.') {
                sb.append(peek());
                advance();
            }
            return new Token(TokenType.NUMBER, sb.toString());
        }

        private Token variable() {
            StringBuilder sb = new StringBuilder();
            while (Character.isLetterOrDigit(peek())) {
                sb.append(peek());
                advance();
            }
            return new Token(TokenType.VARIABLE, sb.toString());
        }
    }

    // Parser & Evaluator combined
    static class Parser {
        private final Lexer lexer;
        private Token currentToken;
        private final Map<String, Double> variables;

        Parser(Lexer lexer, Map<String, Double> variables) {
            this.lexer = lexer;
            this.variables = variables;
            this.currentToken = lexer.nextToken();
        }

        private void eat(TokenType type) {
            if (currentToken.type == type) {
                currentToken = lexer.nextToken();
            } else {
                throw new RuntimeException("Expected token " + type + " but got " + currentToken.type);
            }
        }

        // Grammar:
        // expr   : term ((PLUS | MINUS) term)*
        // term   : factor ((MULT | DIV) factor)*
        // factor : base (POW factor)?
        // base   : NUMBER | VARIABLE | LPAREN expr RPAREN | MINUS factor

        double parseExpression() {
            return expr();
        }

        private double expr() {
            double result = term();
            while (currentToken.type == TokenType.PLUS || currentToken.type == TokenType.MINUS) {
                if (currentToken.type == TokenType.PLUS) {
                    eat(TokenType.PLUS);
                    result += term();
                } else {
                    eat(TokenType.MINUS);
                    result -= term();
                }
            }
            return result;
        }

        private double term() {
            double result = factor();
            while (currentToken.type == TokenType.MULT || currentToken.type == TokenType.DIV) {
                if (currentToken.type == TokenType.MULT) {
                    eat(TokenType.MULT);
                    result *= factor();
                } else {
                    eat(TokenType.DIV);
                    double divisor = factor();
                    if (divisor == 0) throw new ArithmeticException("Division by zero");
                    result /= divisor;
                }
            }
            return result;
        }

        private double factor() {
            double baseValue = base();
            if (currentToken.type == TokenType.POW) {
                eat(TokenType.POW);
                baseValue = Math.pow(baseValue, factor());
            }
            return baseValue;
        }

        private double base() {
            Token token = currentToken;
            switch (token.type) {
                case NUMBER:
                    eat(TokenType.NUMBER);
                    return Double.parseDouble(token.value);
                case VARIABLE:
                    eat(TokenType.VARIABLE);
                    return variables.getOrDefault(token.value, 0.0);
                case LPAREN:
                    eat(TokenType.LPAREN);
                    double val = expr();
                    eat(TokenType.RPAREN);
                    return val;
                case MINUS:
                    eat(TokenType.MINUS);
                    return -factor();
                default:
                    throw new RuntimeException("Unexpected token: " + token);
            }
        }
    }

    // Main Program
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Double> variables = new HashMap<>();

        System.out.println("🔢 Welcome to the Java Expression Evaluator!");
        System.out.println("Supports +, -, *, /, ^, parentheses, and variables (like x, y).");
        System.out.println("Type 'exit' to quit.\n");

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("exit")) break;

            try {
                // Variable assignment (e.g., x = 5)
                if (input.contains("=")) {
                    String[] parts = input.split("=");
                    String varName = parts[0].trim();
                    String expr = parts[1].trim();
                    double value = new Parser(new Lexer(expr), variables).parseExpression();
                    variables.put(varName, value);
                    System.out.println(varName + " = " + value);
                } else {
                    double result = new Parser(new Lexer(input), variables).parseExpression();
                    System.out.println("Result: " + result);
                }
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        }

        System.out.println("Goodbye!");
        scanner.close();
    }
}
