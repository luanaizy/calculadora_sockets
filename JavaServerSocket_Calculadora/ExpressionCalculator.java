import java.util.Stack;

public class ExpressionCalculator {

    public double calcular(String expr) throws Exception {
        String postfix = toPostfix(expr); //converte a expressao para notacao pos fixa, que facilita o calculo
        return evalPostfix(postfix);
    }

    private String toPostfix(String infix) {

        StringBuilder out = new StringBuilder(); //onde ficará a saída em notação pos fixa
        Stack<Character> stack = new Stack<>(); //pilha de operadores
        StringBuilder numberBuffer = new StringBuilder(); //buffer

        infix = infix.replace(" ", ""); //remove espaços

        for (int i = 0; i < infix.length(); i++) { //para cada caractere

            char c = infix.charAt(i);

            if (Character.isDigit(c) || c == '.') {
                numberBuffer.append(c);  //se for número, guarda no buffer
            }
            else { //se não é número

                // coloca número acumulado na saída
                if (numberBuffer.length() > 0) {
                    out.append(numberBuffer).append(" ");
                    numberBuffer.setLength(0);
                }
                // se for parentese abrindo, empilha
                if (c == '(') {
                    stack.push(c);
                }
                //se for parentese fechando, desempilha ate achar o parentese abrindo
                else if (c == ')') {
                    while (!stack.isEmpty() && stack.peek() != '(')
                        out.append(stack.pop()).append(" "); //vai colocando os valores na saída

                    if (stack.isEmpty())
                        throw new RuntimeException("Parêntese sem par");

                    stack.pop(); // remove '('
                }
                else if (isOp(c)) { //se for operador 
                    while (!stack.isEmpty() && isOp(stack.peek()) &&
                           prioridade(stack.peek()) >= prioridade(c)) //verifica a prioridade e aí coloca os operadores na saída em ordem de prioridade
                        out.append(stack.pop()).append(" ");

                    stack.push(c);//empilha o operador
                }
            }
        }

        // flush final do número
        if (numberBuffer.length() > 0)
            out.append(numberBuffer).append(" ");

        // esvazia operadores restantes na pilha
        while (!stack.isEmpty()) {
            char op = stack.pop();
            if (op == '(')
                throw new RuntimeException("Parêntese sem par");
            out.append(op).append(" ");
        }

        return out.toString().trim();
    }

    private double evalPostfix(String postfix) throws Exception { //percorre o postfix e calcula o resultado

        Stack<Double> stack = new Stack<>(); //cria a pilha

        for (String token : postfix.split("\\s+")) { //divide a string em tokens (caracteres)

            if (token.matches("\\d+(\\.\\d+)?")) { //se o caractere for um numero, empilha
                stack.push(Double.parseDouble(token));
            }
            else if (token.length() == 1 && isOp(token.charAt(0))) {//se for um operador, tenta fazer a operação

                if (stack.size() < 2) //checa se tem pelo menos dois operadores
                    throw new RuntimeException("Expressão inválida");

                double b = stack.pop(); //retira o segundo operador da pilha
                double a = stack.pop(); //retira o primeiro operador da pilha
                stack.push( aplicaOperacao(a, b, token.charAt(0)) ); //retorna para a pilha o resultado da operação
            }
        }

        if (stack.size() != 1)//no fim, deve sobrar apenas um valor, o resultado
            throw new RuntimeException("Expressão inválida");

        return stack.pop(); //retorna o resultado
    }

    private boolean isOp(char c) { //verifica se é um operador
        return c=='+' || c=='-' || c=='*' || c=='/';
    }

    private int prioridade(char c) {//verifica a prioridade (2:(* e /), 1:(+ e -))
        return (c=='+' || c=='-') ? 1 : 2;
    }

	private double aplicaOperacao(double a, double b, char op) {//aplica a operação da calculadora
		Calculadora calc = new Calculadora();
		switch (op) {
	        case '+': return calc.soma(a, b);
	        case '-': return calc.subtrai(a, b);
	        case '*': return calc.multiplica(a, b);
	        case '/': return calc.divide(a, b);
	        default: throw new RuntimeException("Operador inválido: " + op);
	    }
	}

}

