import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

public class CalculadoraServerSocket {

    public static void main(String[] args) {

        ServerSocket server;
        BufferedReader entrada;
        DataOutputStream saida;

        Calculadora calc = new Calculadora();
        ExpressionCalculator exprCalc = new ExpressionCalculator();

        try {
            server = new ServerSocket(9090); //abre a porta 9090 esperando conexoes

            System.out.println("Servidor iniciando...");

            while (true) {

                Socket conn = server.accept(); //recebe requisicao
                System.out.println("Nova requisicao");

                entrada = new BufferedReader(new InputStreamReader(conn.getInputStream())); //objeto para receber dados do cliente
                saida   = new DataOutputStream(conn.getOutputStream()); //objeto para enviar dados ao cliente

                String tipo = entrada.readLine(); //tipo de cálculo recebido do cliente
                String resposta = "";

                if (tipo.equals("BASICO")) { //se o requisitado foi o servidor calcular operações simples e enviá-las ao cliente
                	//calcula operação simples

                    String operacao = entrada.readLine();
                    String oper1    = entrada.readLine();
                    String oper2    = entrada.readLine();

                    switch (Integer.parseInt(operacao)) {
                        case 1:
                            resposta = "" + calc.soma(Double.parseDouble(oper1), Double.parseDouble(oper2));
                            break;

                        case 2:
                            resposta = "" + calc.subtrai(Double.parseDouble(oper1), Double.parseDouble(oper2));
                            break;

                        case 3:
                            resposta = "" + calc.divide(Double.parseDouble(oper1), Double.parseDouble(oper2));
                            break;

                        case 4:
                            resposta = "" + calc.multiplica(Double.parseDouble(oper1), Double.parseDouble(oper2));
                            break;

                        default:
                            resposta = "Operação inválida!";
                            break;
                    }
                }
                else if (tipo.equals("EXPRESSAO")) { //se o cálculo requisitado foi do servidor calcular a expressão completa
                	//calcula expressao

                    String expr = entrada.readLine();

                    try {
                        double r = exprCalc.calcular(expr);
                        resposta = "" + r;
                    } catch (Exception e) {
                        e.printStackTrace();
                        resposta = "Erro ao processar expressão";
                    }

                }

                saida.writeBytes(resposta + "\n"); //envia resposta ao cliente
                saida.flush();
                conn.close(); //fecha a conexão
            }

        } catch (IOException e) {//captura alguma exceção e printa
            e.printStackTrace(); 
        }
    }
}
