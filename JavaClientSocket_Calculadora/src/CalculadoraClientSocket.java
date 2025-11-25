import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.Scanner;

public class CalculadoraClientSocket {

    public static final String ENDERECO_IP = "127.0.0.1"; //armazena o endereço ip desejado

    public double executarOperacao(int operacao, double oper1, double oper2) {
    	//funcao usada quando o usuario requisita o calculo pela primeira implementacao, ou seja, 
    	// quando o cliente divide a expressao em operacoes
    	//simples e requisita o cálculo delas ao servidor
        double result = 0;

        try {
            Socket clientSocket = new Socket(ENDERECO_IP, 9090); //abre conexao com servidor
            DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream());//cria stream para enviar dados

            //envia quatro linhas ao servidor
            out.writeBytes("BASICO\n");//tipo de calculo
            out.writeBytes(operacao + "\n");//numero da operacao
            out.writeBytes(oper1 + "\n");
            out.writeBytes(oper2 + "\n");
            out.flush();

            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            result = Double.parseDouble(in.readLine()); //armazena o resultado retornado pelo servidor

            clientSocket.close();//fecha a conexão

        } catch (IOException e) {//captura possível exceção
            e.printStackTrace();
        }

        return result; //retorna o resultado
    }


    public static double enviarExpressaoInteira(String expr) {
    	//função usada quando o usuario solicita o calculo pela segunda implementacao, ou seja,
    	//quando o cliente envia a expressao inteira ao servidor e este calcula o resultado e o retorna
        try {
            Socket clientSocket = new Socket(ENDERECO_IP, 9090);//abre conexao com servidor
            DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream());//cria stream para enviar dados

            //envia duas linhas ao servidor
            out.writeBytes("EXPRESSAO\n");//tipo do calculo
            out.writeBytes(expr + "\n");//expressao
            out.flush();

            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            String resposta = in.readLine();//recebe resposta do servidor

            try {
                return Double.parseDouble(resposta);
            } catch (NumberFormatException e) {
                System.out.println("Erro vindo do servidor: " + resposta);
                return 0;
            }

        } catch (IOException e) {
            e.printStackTrace();
            return 0;
        }
    }


//interface no terminal do cliente
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        ExpressionHandler handler = new ExpressionHandler();
        System.out.println("CALCULADORA");

        while (true) {

            System.out.print("\nDigite a expressão (ou 'sair'): ");
            String expr = scanner.nextLine();

            if (expr.equalsIgnoreCase("sair")) { //para o loop caso o usuário deseje
                System.out.println("Encerrando...");
                break;
            }

            System.out.println("Escolha o modo:"); //pergunta o modo de cálculo desejado
            System.out.println("1 - Cliente decompõe expressão (várias chamadas básicas)");
            System.out.println("2 - Servidor calcula expressão inteira");
            System.out.print("Opção: ");

            String opcao = scanner.nextLine(); //captura input
            double resultado = 0;

            try {

                if (opcao.equals("1")) {
                    // primeira implementação
                    resultado = handler.calcularExpressao(expr);
                    System.out.println("Resultado (via cliente): " + resultado);
                }
                else if (opcao.equals("2")) {
                    // segunda implementação
                    resultado = enviarExpressaoInteira(expr);
                    System.out.println("Resultado (via servidor): " + resultado);
                }
                else {
                    System.out.println("Opção inválida!");
                }

            } catch (Exception e) {
                System.out.println("Erro ao processar: " + e.getMessage());
            }
        }

        scanner.close();
    }
}
