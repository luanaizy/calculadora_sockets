public class Calculadora {
    public String sayHello(String nome, String sobrenome) {
        return "Fala "+ nome + " " + sobrenome;
    }
    public double soma(double oper1, double oper2) {
    	//soma os dois operadores
        return oper1 + oper2;
    }
    public double subtrai(double oper1, double oper2) {
    	//subtrai os dois operadores
        return oper1 - oper2;
    }

    public double multiplica(double oper1, double oper2) {
    	//multiplica os dois operadores
        return oper1 * oper2;
    }

    public double divide(double oper1, double oper2) {
        if (oper2 == 0) {
        	//joga exceção ao tentar divisão por zero
            throw new IllegalArgumentException("Divisão por zero não permitida");
        }
        //divide os dois operadores
        return oper1 / oper2;
    }
}