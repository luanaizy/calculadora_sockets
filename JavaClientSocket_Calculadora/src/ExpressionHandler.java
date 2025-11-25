import java.util.Stack;

public class ExpressionHandler {

    private final CalculadoraClientSocket client;

    public ExpressionHandler() {
        this.client = new CalculadoraClientSocket();
    }

    // Converte expressão em postfix e avalia usando chamadas ao servidor
    public double calcularExpressao(String expr) throws Exception {

        String postfix = infixParaPostfix(expr);
        return avaliarPostfix(postfix);
    }

    // ======== PARSER (Shunting Yard) ========

    private String infixParaPostfix(String infix) {

        Stack<Character> stack = new Stack<>(); //pilha de operadores
        StringBuilder out = new StringBuilder(); //onde ficará a saída em notação pos fixa
        StringBuilder number = new StringBuilder(); //buffer

        infix = infix.replace(" ", ""); //remove espacos

        for (int i = 0; i < infix.length(); i++) { //para cada caractere

            char c = infix.charAt(i);//pega o caractere

            
            if (Character.isDigit(c) || c == '.') {
                number.append(c); //se for numero, guarda no buffer
            }
            else { //se não é número

                // já coloca número acumulado na saída
                if (number.length() > 0) {
                    out.append(number).append(" ");
                    number.setLength(0);
                }
                
                //se for parentese abrindo, empilha
                if (c == '(') {
                    stack.push(c);
                }
              //se for parentese fechando, desempilha ate achar o parentese abrindo
                else if (c == ')') {
                    while (!stack.isEmpty() && stack.peek() != '(') {
                        out.append(stack.pop()).append(" ");//vai colocando os valores na saída
                    }
                    stack.pop(); // remove '('
                }
                else if (isOp(c)) {//se for operador
                    while (!stack.isEmpty() && isOp(stack.peek()) &&
                           prioridade(stack.peek()) >= prioridade(c)) {//verifica a prioridade e aí coloca os operadores na saída em ordem de prioridade
                        out.append(stack.pop()).append(" ");
                    }
                    stack.push(c); //empilha o operador
                }
            }
        }

        // flush final do número
        if (number.length() > 0) {
            out.append(number).append(" ");
        }

        // esvazia operadores restantes n pilha
        while (!stack.isEmpty()) {
            out.append(stack.pop()).append(" ");
        }

        return out.toString().trim();
    }

    private double avaliarPostfix(String postfix) throws Exception {//percorre o postfix e calcula o resultado

        Stack<Double> stack = new Stack<>(); //cria a pilha

        for (String token : postfix.split("\\s+")) {//divide a string em tokens (caracteres)

            if (token.isEmpty()) continue; //verifica se ta vazio, caso sim passa para o proximo

            // se for um número, empilha
            if (token.matches("\\d+(\\.\\d+)?")) {
                stack.push(Double.parseDouble(token));
            }
         
            else if (token.length() == 1 && isOp(token.charAt(0))) {//se for um operador, envia a operacao ao servidor

                double b = stack.pop(); //retira o segundo operador da pilha
                double a = stack.pop(); //retira o primeiro operador da pilha

                int codigo = operadorParaCodigo(token.charAt(0)); //pega qual o numero da operacao correspondente (1 soma, 2 subtracao...)

                double resultado = client.executarOperacao(codigo, a, b); //requisita operacao ao servidor

                stack.push(resultado); //empilha novamente o resultado
            }
        }
        //no final, sobra apenas um valor, o resultado, que é retornado
        return stack.pop();
    }

    private boolean isOp(char c) { //verifica se é operador
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    private int prioridade(char op) { //checa prioridade do operador
        return (op == '+' || op == '-') ? 1 : 2;
    }

    private int operadorParaCodigo(char op) { //verifica qual é o codigo correspondente
        switch (op) {
            case '+': return 1;
            case '-': return 2;
            case '/': return 3;
            case '*': return 4;
        }
        return -1;
    }
}
