import java.time.LocalDateTime;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;
import negocio.*;

public class Main {
    public static void main(String[] args) {
        ConexaoBD db = new ConexaoBD();
        db.inicializarBanco();

        AtivoDAO ativoDAO = new AtivoDAO();
        ChamadoDAO chamadoDAO = new ChamadoDAO();
        Scanner scanner = new Scanner(System.in);

        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n=== TECHLAB INVENTORY & SERVICE DESK ===");
            System.out.println("1. Cadastrar Ativo de TI");
            System.out.println("2. Listar Todos os Ativos (e Verificar Custos > R$ 500)");
            System.out.println("3. Abrir Chamado de Suporte");
            System.out.println("4. Listar Todos os Chamados");
            System.out.println("5. Fechar Chamado e Liberar Ativo");
            System.out.println("6. Deletar Ativo por ID");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = scanner.nextInt();
                scanner.nextLine(); // limpa buffer

                switch (opcao) {
                    case 1 -> cadastrarAtivo(scanner, ativoDAO);
                    case 2 -> listarAtivos(ativoDAO);
                    case 3 -> abrirChamado(scanner, ativoDAO, chamadoDAO);
                    case 4 -> listarChamados(chamadoDAO);
                    case 5 -> fecharChamado(scanner, ativoDAO, chamadoDAO);
                    case 6 -> {
                        System.out.print("Digite o ID do ativo para excluir: ");
                        int idDel = scanner.nextInt();
                        ativoDAO.deletar(idDel);
                        System.out.println("Operação de exclusão concluída.");
                    }
                    case 0 -> System.out.println("Encerrando TechLab...");
                    default -> System.out.println("Opção inválida!");
                }
            } catch (InputMismatchException e) {
                System.out.println("Erro de entrada: digite apenas números válidos.");
                scanner.nextLine();
            } catch (EquipamentoNaoEncontradoException | FalhaConexaoBDException e) {
                System.out.println("Alerta do Sistema: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void cadastrarAtivo(Scanner sc, AtivoDAO dao) {
        System.out.println("Tipo: 1-Servidor | 2-Estação de Trabalho | 3-Dispositivo de Rede");
        int tipo = sc.nextInt();
        sc.nextLine();

        System.out.print("Código Patrimônio (ex: PAT-101): ");
        String pat = sc.nextLine();
        System.out.print("Modelo: ");
        String modelo = sc.nextLine();

        AtivoTI novo;
        if (tipo == 1) {
            System.out.print("IP Estático: ");
            String ip = sc.nextLine();
            System.out.print("Sistema Operacional: ");
            String so = sc.nextLine();
            System.out.print("Capacidade RAM (GB): ");
            int ram = sc.nextInt();
            novo = new Servidor(pat, modelo, "Ativo", LocalDateTime.now(), ip, so, ram);
        } else if (tipo == 2) {
            System.out.print("Usuário Alocado: ");
            String user = sc.nextLine();
            System.out.print("Departamento: ");
            String dep = sc.nextLine();
            novo = new EstacaoTrabalho(pat, modelo, "Ativo", LocalDateTime.now(), user, dep);
        } else {
            System.out.print("Número de Portas: ");
            int portas = sc.nextInt();
            novo = new DispositivoRede(pat, modelo, "Ativo", LocalDateTime.now(), portas);
        }

        dao.salvar(novo);
        System.out.println("Ativo cadastrado com sucesso! ID gerado no banco: " + novo.getid());
    }

    private static void listarAtivos(AtivoDAO dao) {
        List<AtivoTI> ativos = dao.listarTodos();
        if (ativos.isEmpty()) {
            System.out.println("Nenhum ativo cadastrado.");
            return;
        }
        for (AtivoTI a : ativos) {
            System.out.println(a);
            if (a.calcularCustoManutencaoMensal() > 500.0) {
                System.out.println("   -> [ALERTA ORÇAMENTO]: Ativo " + a.getcodigoPatrimonio() + " exige revisão!");
            }
        }
    }

    private static void abrirChamado(Scanner sc, AtivoDAO ativoDAO, ChamadoDAO chamadoDAO)
            throws EquipamentoNaoEncontradoException {
        System.out.print("ID do Ativo relacionado: ");
        int idAtivo = sc.nextInt();
        sc.nextLine();

        AtivoTI ativo = ativoDAO.buscarPorId(idAtivo);

        System.out.print("Título do Chamado: ");
        String titulo = sc.nextLine();
        System.out.print("Descrição: ");
        String desc = sc.nextLine();
        System.out.print("Prioridade (Baixa/Media/Alta): ");
        String prio = sc.nextLine();

        ChamadoSuporte chamado = new ChamadoSuporte(titulo, desc, prio, LocalDateTime.now(), ativo);
        chamadoDAO.salvar(chamado);

        ativo.setstatus("EmManutencao");
        ativoDAO.atualizar(ativo);

        chamado.enviarAlerta("Chamado aberto para " + ativo.getcodigoPatrimonio() + " (Status: EmManutencao)");
    }

    private static void listarChamados(ChamadoDAO dao) {
        List<ChamadoSuporte> chamados = dao.listarTodos();
        if (chamados.isEmpty()) {
            System.out.println("Nenhum chamado registrado.");
            return;
        }
        for (ChamadoSuporte c : chamados) {
            System.out.printf("Chamado #%d | %s | Prioridade: %s | Aberto: %s | Ativo: %s%n",
                    c.getId(), c.getTitulo(), c.getPrioridade(),
                    c.isAberto() ? "Sim" : "Não",
                    c.getAtivoRelacionado().getcodigoPatrimonio());
        }
    }

    private static void fecharChamado(Scanner sc, AtivoDAO ativoDAO, ChamadoDAO chamadoDAO)
            throws EquipamentoNaoEncontradoException {
        System.out.print("ID do Chamado para fechar: ");
        int idChamado = sc.nextInt();
        ChamadoSuporte chamado = chamadoDAO.buscarPorId(idChamado);

        chamado.fecharChamado();
        chamadoDAO.atualizar(chamado);

        AtivoTI ativo = chamado.getAtivoRelacionado();
        ativo.setstatus("Ativo");
        ativoDAO.atualizar(ativo);

        System.out.println("Chamado #" + idChamado + " fechado e ativo " + ativo.getcodigoPatrimonio() + " voltou para Ativo.");
    }
}