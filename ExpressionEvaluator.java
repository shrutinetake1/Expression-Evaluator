import java.util.*;

public class ExpressionEvaluator {

    enum TokenType {
        NUMBER, VARIABLE, PLUS, MINUS, MULT, DIV, POW, LPAREN, RPAREN, EOF
    }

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

        double parseExpression() {
            return expr();
        }

        // Grammar:
        // expr   : term ((PLUS | MINUS) term)*
        // term   : factor ((MULT | DIV) factor)*
        // factor : base (POW factor)?
        // base   : NUMBER | VARIABLE | FUNCTION LPAREN expr RPAREN | LPAREN expr RPAREN | MINUS factor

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
                    // Could be a variable or a function
                    String name = token.value;
                    eat(TokenType.VARIABLE);
                    if (currentToken.type == TokenType.LPAREN) {
                        eat(TokenType.LPAREN);
                        double arg = expr();
                        eat(TokenType.RPAREN);
                        return evalFunction(name, arg);
                    } else {
                        return variables.getOrDefault(name, 0.0);
                    }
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

        private double evalFunction(String name, double arg) {
            switch (name.toLowerCase()) {
                case "sin": return Math.sin(Math.toRadians(arg));
                case "cos": return Math.cos(Math.toRadians(arg));
                case "tan": return Math.tan(Math.toRadians(arg));
                case "sqrt": return Math.sqrt(arg);
                case "log": return Math.log(arg);
                case "abs": return Math.abs(arg);
                default: throw new RuntimeException("Unknown function: " + name);
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Double> variables = new HashMap<>();

        System.out.println("🔢 Java Expression Evaluator (with Functions)");
        System.out.println("Supports +, -, *, /, ^, parentheses, variables, and functions:");
        System.out.println("sin(x), cos(x), tan(x), sqrt(x), log(x), abs(x)");
        System.out.println("Type 'exit' to quit.\n");

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("exit")) break;

            try {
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
