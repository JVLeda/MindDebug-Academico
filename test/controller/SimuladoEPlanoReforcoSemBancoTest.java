package controller;

import controller.administrador.PainelAdministradorController;
import controller.aluno.SimuladoAlunoController;
import controller.comum.ResultadosSimuladoController;
import controller.professor.AulaController;
import controller.professor.BancoDeQuestoesController;
import controller.professor.PlanoReforcoController;
import controller.professor.SimuladoController;
import dao.BancoDados;
import excecao.AcessoNegadoException;
import excecao.DadoInvalidoException;
import excecao.MindDebugException;
import excecao.RegraDeNegocioException;
import model.AlternativaItem;
import model.Aula;
import model.CompetenciaEnade;
import model.ComponenteEnade;
import model.CriterioRubrica;
import model.Dificuldade;
import model.Estudante;
import model.FinalidadeSimulado;
import model.FonteNormativa;
import model.ItemAvaliacao;
import model.Materia;
import model.MatrizEnade;
import model.Monitor;
import model.ObjetoConhecimento;
import model.Participacao;
import model.PercepcaoSimulado;
import model.PlanoReforco;
import model.Professor;
import model.QuestaoDiscursiva;
import model.QuestaoObjetiva;
import model.RespostaDiscursiva;
import model.Simulado;
import model.Usuario;

import java.util.Date;
import java.util.HashMap;

public class SimuladoEPlanoReforcoSemBancoTest {
    private static int proximoId = 990000;

    private static BancoDados banco;
    private static Usuario admin;
    private static Professor professor;
    private static Monitor monitor;
    private static Estudante aluno;
    private static Materia materia;
    private static CompetenciaEnade competenciaGeral;
    private static CompetenciaEnade competenciaEspecifica;
    private static ObjetoConhecimento temaGeral;
    private static ObjetoConhecimento objetoEspecifico;
    private static ObjetoConhecimento outroObjeto;

    public static void main(String[] args) {
        banco = DadosDeTesteEmMemoria.montar();
        admin = banco.buscarUsuarioPorLogin("admin");
        materia = banco.getCursos().get(0).getPeriodos().get(0).getMaterias().get(0);
        professor = materia.getProfessor();
        monitor = materia.getMonitores().get(0);
        aluno = materia.getEstudantes().get(0);
        montarMatriz();

        testarQuestoes();
        testarSimuladoNoModelo();
        testarParticipacao();
        testarPercepcaoENotaDiscursiva();
        testarPlanoNoModelo();
        testarBancoDeQuestoesController();
        testarSimuladoController();
        testarSimuladoAlunoController();
        testarResultados();
        testarPlanoReforcoController();
        testarMetaDoPlano();
        testarAulaComObjetos();
        testarPainelDoAdministrador();
    }

    private static void montarMatriz() {
        FonteNormativa fonte = new FonteNormativa("Portaria de teste", "", "Vigente", "", new Date());
        fonte.setArea(banco.getCursos().get(0).getArea());
        competenciaGeral = new CompetenciaEnade(2026, ComponenteEnade.FORMACAO_GERAL, "FG1", "Ler e interpretar", fonte);
        competenciaEspecifica = new CompetenciaEnade(2026, ComponenteEnade.ESPECIFICO, "CE1", "Projetar sistemas", fonte);
        temaGeral = new ObjetoConhecimento(2026, ComponenteEnade.FORMACAO_GERAL, 1, "Etica", fonte);
        objetoEspecifico = new ObjetoConhecimento(2026, ComponenteEnade.ESPECIFICO, 5, "Banco de dados", fonte);
        outroObjeto = new ObjetoConhecimento(2026, ComponenteEnade.ESPECIFICO, 6, "Engenharia de software", fonte);
        competenciaGeral.setId(novoId());
        competenciaEspecifica.setId(novoId());
        temaGeral.setId(novoId());
        objetoEspecifico.setId(novoId());
        outroObjeto.setId(novoId());
        MatrizEnade matriz = new MatrizEnade();
        matriz.adicionarFonte(fonte);
        matriz.adicionarCompetencia(competenciaGeral);
        matriz.adicionarCompetencia(competenciaEspecifica);
        matriz.adicionarObjeto(temaGeral);
        matriz.adicionarObjeto(objetoEspecifico);
        matriz.adicionarObjeto(outroObjeto);
        banco.setMatrizEnade(matriz);
    }

    private static void testarQuestoes() {
        QuestaoObjetiva questao = new QuestaoObjetiva(professor, competenciaEspecifica, objetoEspecifico, Dificuldade.MEDIO,
                "", "Qual comando cria uma tabela?", "");
        verificar(recusa(questao), "questao sem as cinco alternativas nao e aprovada");
        boolean foraDeOrdem = false;
        try {
            questao.adicionarAlternativa(new AlternativaItem('B', "texto", "porque", false));
        } catch (MindDebugException esperado) {
            foraDeOrdem = true;
        }
        verificar(foraDeOrdem, "alternativas entram em ordem de A a E");

        QuestaoObjetiva completa = objetiva(objetoEspecifico, 0);
        completa.aprovar();
        verificar(completa.isAprovado() && completa.getSituacao().equals("Aprovado"), "questao completa e aprovada");

        QuestaoDiscursiva curta = new QuestaoDiscursiva(professor, competenciaEspecifica, objetoEspecifico, Dificuldade.FACIL,
                "", "Explique", "");
        verificar(recusa(curta), "discursiva com enunciado curto nao e aprovada");
        verificar(!curta.isObjetiva() && curta.getAlternativas().isEmpty(), "discursiva nao tem alternativas");
    }

    private static void testarSimuladoNoModelo() {
        Simulado simulado = new Simulado("Diagnostico", FinalidadeSimulado.DIAGNOSTICO, new Date());
        QuestaoObjetiva rascunho = new QuestaoObjetiva(professor, competenciaEspecifica, objetoEspecifico, Dificuldade.MEDIO,
                "", "Enunciado em rascunho", "");
        boolean recusouRascunho = false;
        try {
            simulado.adicionarItem(rascunho);
        } catch (RegraDeNegocioException esperado) {
            recusouRascunho = true;
        }
        verificar(recusouRascunho, "questao em rascunho nao entra no simulado");

        boolean recusouVazio = false;
        try {
            simulado.publicar();
        } catch (RegraDeNegocioException esperado) {
            recusouVazio = true;
        }
        verificar(recusouVazio, "simulado sem questao nao e publicado");

        QuestaoObjetiva aprovada = objetiva(objetoEspecifico, 0);
        aprovada.aprovar();
        simulado.adicionarItem(aprovada);
        boolean repetida = false;
        try {
            simulado.adicionarItem(aprovada);
        } catch (RegraDeNegocioException esperado) {
            repetida = true;
        }
        verificar(repetida, "a mesma questao nao entra duas vezes");

        boolean encerrouRascunho = false;
        try {
            simulado.encerrar();
        } catch (RegraDeNegocioException esperado) {
            encerrouRascunho = true;
        }
        verificar(encerrouRascunho, "rascunho nao e encerrado");

        testarSimuladoPublicado(simulado, aprovada);
    }

    private static void testarSimuladoPublicado(Simulado simulado, QuestaoObjetiva aprovada) {
        simulado.publicar();
        boolean mudouPublicado = false;
        try {
            simulado.removerItem(aprovada);
        } catch (RegraDeNegocioException esperado) {
            mudouPublicado = true;
        }
        verificar(mudouPublicado && simulado.getItens().size() == 1, "simulado publicado nao muda as questoes");
        verificar(FinalidadeSimulado.VALE_NOTA.isValeNota() && !FinalidadeSimulado.DIAGNOSTICO.isValeNota(),
                "so a finalidade Vale nota conta na nota");
        simulado.encerrar();
        verificar(!simulado.isAberto(), "simulado encerrado nao recebe respostas");
    }

    private static void testarParticipacao() {
        QuestaoObjetiva primeira = objetiva(objetoEspecifico, 0);
        QuestaoObjetiva segunda = objetiva(outroObjeto, 1);
        primeira.aprovar();
        segunda.aprovar();
        Simulado simulado = new Simulado("Revisao", FinalidadeSimulado.REVISAO_TEMATICA, new Date());
        simulado.adicionarItem(primeira);
        simulado.adicionarItem(segunda);
        simulado.publicar();

        Participacao participacao = aluno.criarParticipacao(simulado, new Date());
        simulado.adicionarParticipacao(participacao);
        verificar(participacao.contarSemResposta() == 2, "duas questoes sem resposta");
        participacao.responderObjetiva(primeira, primeira.getAlternativas().get(3));
        participacao.responderObjetiva(primeira, primeira.getAlternativas().get(0));
        verificar(participacao.getRespostasObjetivas().size() == 1 && participacao.buscarRespostaObjetiva(primeira).isAcertou(),
                "a nova escolha troca a resposta anterior");
        participacao.responderObjetiva(segunda, segunda.getAlternativas().get(4));
        verificar(participacao.percentualDeAcertos() == 50, "uma de duas certas: 50%");
        verificar(simulado.mediaNos(simulado.getItens()) == -1, "participacao nao finalizada nao entra na media");
        participacao.finalizar();
        verificar(simulado.mediaNos(simulado.getItens()) == 50, "media da turma com a participacao finalizada");
        verificar(simulado.mediaNos(simulado.itensDoObjeto(outroObjeto)) == 0, "media no objeto que o aluno errou");
        boolean mudou = false;
        try {
            participacao.responderObjetiva(segunda, segunda.getAlternativas().get(1));
        } catch (RegraDeNegocioException esperado) {
            mudou = true;
        }
        verificar(mudou, "depois de finalizar as respostas nao mudam");

        boolean professorRespondeu = false;
        try {
            professor.criarParticipacao(simulado, new Date());
        } catch (AcessoNegadoException esperado) {
            professorRespondeu = true;
        }
        verificar(professorRespondeu, "so o aluno cria participacao (polimorfismo)");
    }

    private static void testarPercepcaoENotaDiscursiva() {
        Simulado simulado = new Simulado("Percepcao", FinalidadeSimulado.DIAGNOSTICO, new Date());
        for (int i = 1; i <= 4; i++) {
            simulado.adicionarPercepcao(new PercepcaoSimulado(i, i % 2 == 0, 5 - i + 1, ""));
        }
        verificar(!simulado.temPercepcoesSuficientes(), "com 4 percepcoes o resumo nao aparece");
        simulado.adicionarPercepcao(new PercepcaoSimulado(5, true, 1, ""));
        verificar(simulado.temPercepcoesSuficientes() && simulado.mediaDaDificuldadePercebida() == 3
                && simulado.percentualTempoSuficiente() == 60, "resumo da percepcao com 5 respostas");

        RespostaDiscursiva resposta = new RespostaDiscursiva(discursiva(), "Texto do aluno");
        verificar(resposta.calcularNota() == 0 && !resposta.isCorrigida(), "sem correcao, nota zero");
        resposta.corrigir(notas(10, 8, 6, 4), "Bom");
        verificar(resposta.calcularNota() == 7 && resposta.getNota(CriterioRubrica.CLAREZA) == 4,
                "nota da discursiva e a media dos criterios");
    }

    private static void testarPlanoNoModelo() {
        QuestaoObjetiva questao = objetiva(objetoEspecifico, 0);
        questao.aprovar();
        Simulado diagnostico = simuladoPublicadoCom(questao, "Diagnostico do plano");
        Simulado reavaliacao = simuladoPublicadoCom(questao, "Reavaliacao do plano");
        responderEFinalizar(diagnostico, questao, 2);
        responderEFinalizar(reavaliacao, questao, 0);

        PlanoReforco plano = new PlanoReforco(objetoEspecifico, null, null, diagnostico, "Revisar SQL", new Date());
        verificar(plano.percentualAntes() == 0 && plano.percentualDepois() == -1 && !plano.temGanhoMedido(),
                "plano aberto: so o antes");
        plano.concluir(reavaliacao, new Date());
        verificar(plano.temGanhoMedido() && plano.calcularGanho() == 100, "antes 0%, depois 100%: ganho de 100 p.p.");
        boolean deNovo = false;
        try {
            plano.concluir(reavaliacao, new Date());
        } catch (RegraDeNegocioException esperado) {
            deNovo = true;
        }
        verificar(deNovo, "plano concluido nao e concluido de novo");
    }

    private static void testarBancoDeQuestoesController() {
        BancoDeQuestoesController questoes = new BancoDeQuestoesController(banco);
        verificar(questoes.listarObjetos(ComponenteEnade.ESPECIFICO).size() == 2
                && questoes.listarCompetencias(ComponenteEnade.FORMACAO_GERAL).size() == 1, "listas da matriz por componente");
        verificar(negouCadastro(questoes, admin), "administrador nao cadastra questao (RN01J)");
        verificar(negouCadastro(questoes, monitor), "monitor nao cadastra questao");
        verificar(negouCadastro(questoes, aluno), "aluno nao cadastra questao");

        boolean misturou = false;
        try {
            questoes.cadastrarDiscursiva(professor, materia, competenciaGeral, objetoEspecifico, Dificuldade.FACIL, "",
                    "Enunciado da questao discursiva", "");
        } catch (RegraDeNegocioException esperado) {
            misturou = true;
        }
        verificar(misturou, "competencia e objeto de componentes diferentes sao recusados");

        boolean semCorreta = false;
        try {
            questoes.cadastrarObjetiva(professor, materia, competenciaEspecifica, objetoEspecifico, Dificuldade.FACIL, "",
                    "Enunciado", "", textos(), textos(), -1);
        } catch (DadoInvalidoException esperado) {
            semCorreta = true;
        }
        verificar(semCorreta, "objetiva sem alternativa correta e recusada");

        boolean faltando = false;
        try {
            questoes.cadastrarObjetiva(professor, materia, competenciaEspecifica, objetoEspecifico, Dificuldade.FACIL, "",
                    "Enunciado", "", new String[] {"a", "b"}, new String[] {"a", "b"}, 0);
        } catch (DadoInvalidoException esperado) {
            faltando = true;
        }
        verificar(faltando, "objetiva com menos de cinco alternativas e recusada");

        testarClassificacaoEAprovacao(questoes);
    }

    private static void testarClassificacaoEAprovacao(BancoDeQuestoesController questoes) {
        boolean semDificuldade = false;
        try {
            questoes.cadastrarDiscursiva(professor, materia, competenciaEspecifica, objetoEspecifico, null, "",
                    "Enunciado da questao discursiva", "");
        } catch (DadoInvalidoException esperado) {
            semDificuldade = true;
        }
        verificar(semDificuldade, "questao sem dificuldade e recusada");

        boolean deFora = false;
        try {
            questoes.aprovar(professor, materia, objetiva(objetoEspecifico, 0));
        } catch (DadoInvalidoException esperado) {
            deFora = true;
        }
        verificar(deFora, "questao de fora do banco da disciplina e recusada");

        QuestaoObjetiva publicada = objetiva(objetoEspecifico, 0);
        publicada.aprovar();
        materia.getItens().add(publicada);
        Simulado simulado = simuladoPublicadoCom(publicada, "Simulado publicado do banco");
        materia.getSimulados().add(simulado);
        boolean voltou = false;
        try {
            questoes.voltarParaRascunho(professor, materia, publicada);
        } catch (RegraDeNegocioException esperado) {
            voltou = true;
        }
        verificar(voltou && publicada.isAprovado(), "questao de simulado publicado continua aprovada");
    }

    private static void testarSimuladoController() {
        SimuladoController simulados = new SimuladoController(banco);
        boolean adminCriou = false;
        try {
            simulados.criarSimulado(admin, materia, "Simulado do admin", FinalidadeSimulado.DIAGNOSTICO);
        } catch (AcessoNegadoException esperado) {
            adminCriou = true;
        }
        verificar(adminCriou, "administrador nao cria simulado (RN01J)");

        boolean semFinalidade = false;
        try {
            simulados.criarSimulado(professor, materia, "Sem finalidade", null);
        } catch (DadoInvalidoException esperado) {
            semFinalidade = true;
        }
        verificar(semFinalidade, "simulado sem finalidade e recusado");

        boolean repetido = false;
        try {
            simulados.criarSimulado(professor, materia, "simulado publicado do banco", FinalidadeSimulado.DIAGNOSTICO);
        } catch (RegraDeNegocioException esperado) {
            repetido = true;
        }
        verificar(repetido, "titulo repetido na disciplina e recusado");

        testarMontagemDoSimulado(simulados);
    }

    private static void testarMontagemDoSimulado(SimuladoController simulados) {
        Simulado rascunho = new Simulado("Rascunho do teste", FinalidadeSimulado.SIMULADO_COMPLETO, new Date());
        rascunho.setId(novoId());
        materia.getSimulados().add(rascunho);
        QuestaoObjetiva emRascunho = objetiva(objetoEspecifico, 0);
        materia.getItens().add(emRascunho);
        boolean entrouRascunho = false;
        try {
            simulados.adicionarQuestao(professor, materia, rascunho, emRascunho);
        } catch (RegraDeNegocioException esperado) {
            entrouRascunho = true;
        }
        verificar(entrouRascunho && rascunho.getItens().isEmpty(), "questao em rascunho nao entra no simulado");

        boolean publicouVazio = false;
        try {
            simulados.publicar(professor, materia, rascunho);
        } catch (RegraDeNegocioException esperado) {
            publicouVazio = true;
        }
        verificar(publicouVazio && rascunho.isRascunho(), "simulado vazio nao e publicado");

        boolean monitorEncerrou = false;
        try {
            simulados.encerrar(monitor, materia, rascunho);
        } catch (AcessoNegadoException esperado) {
            monitorEncerrou = true;
        }
        verificar(monitorEncerrou, "monitor nao encerra simulado");

        verificar(simulados.listarQuestoesDisponiveis(materia, rascunho).size() == 1,
                "so as questoes aprovadas aparecem para montar o simulado");

        testarCorrecaoDoSimulado(simulados);
    }

    private static void testarCorrecaoDoSimulado(SimuladoController simulados) {
        QuestaoDiscursiva questao = discursiva();
        questao.aprovar();
        Simulado comDiscursiva = simuladoPublicadoCom(questao, "Simulado com discursiva");
        materia.getSimulados().add(comDiscursiva);
        Participacao participacao = aluno.criarParticipacao(comDiscursiva, new Date());
        comDiscursiva.adicionarParticipacao(participacao);
        RespostaDiscursiva resposta = participacao.responderDiscursiva(questao, "Minha resposta");
        boolean corrigiuAberta = false;
        try {
            simulados.corrigirDiscursiva(professor, materia, comDiscursiva, resposta, notas(5, 5, 5, 5), "");
        } catch (DadoInvalidoException esperado) {
            corrigiuAberta = true;
        }
        verificar(corrigiuAberta, "resposta de quem nao finalizou nao e corrigida");
        participacao.finalizar();
        boolean notaAlta = false;
        try {
            simulados.corrigirDiscursiva(professor, materia, comDiscursiva, resposta, notas(11, 5, 5, 5), "");
        } catch (DadoInvalidoException esperado) {
            notaAlta = true;
        }
        verificar(notaAlta && !resposta.isCorrigida(), "nota acima de 10 num criterio e recusada");
        HashMap<CriterioRubrica, Integer> incompleta = new HashMap<>();
        incompleta.put(CriterioRubrica.CLAREZA, 5);
        boolean faltouCriterio = false;
        try {
            simulados.corrigirDiscursiva(professor, materia, comDiscursiva, resposta, incompleta, "");
        } catch (DadoInvalidoException esperado) {
            faltouCriterio = true;
        }
        verificar(faltouCriterio, "correcao sem todos os criterios e recusada");
    }

    private static void testarSimuladoAlunoController() {
        SimuladoAlunoController simulados = new SimuladoAlunoController(banco);
        for (Simulado simulado : simulados.listarSimulados(aluno, materia)) {
            verificar(!simulado.isRascunho(), "aluno nao ve simulado em rascunho");
        }

        boolean professorIniciou = false;
        try {
            simulados.iniciar(professor, materia, materia.getSimulados().get(0));
        } catch (AcessoNegadoException esperado) {
            professorIniciou = true;
        }
        verificar(professorIniciou, "professor nao responde simulado");

        Materia outra = banco.getCursos().get(0).getPeriodos().get(1).getMaterias().get(0);
        boolean deFora = false;
        try {
            simulados.listarSimulados(aluno, outra);
        } catch (AcessoNegadoException esperado) {
            deFora = true;
        }
        verificar(deFora, "aluno nao responde simulado de disciplina em que nao esta");

        Simulado rascunho = buscarSimulado("Rascunho do teste");
        boolean iniciouRascunho = false;
        try {
            simulados.iniciar(aluno, materia, rascunho);
        } catch (RegraDeNegocioException esperado) {
            iniciouRascunho = true;
        }
        verificar(iniciouRascunho, "simulado em rascunho nao e respondido");

        testarRespostasDoAluno(simulados);
    }

    private static void testarRespostasDoAluno(SimuladoAlunoController simulados) {
        Simulado comDiscursiva = buscarSimulado("Simulado com discursiva");
        Participacao finalizada = comDiscursiva.buscarParticipacaoDe(aluno);
        verificar(simulados.iniciar(aluno, materia, comDiscursiva) == finalizada, "iniciar de novo devolve a mesma participacao");
        boolean mudouFinalizada = false;
        try {
            simulados.responderDiscursiva(aluno, finalizada, comDiscursiva.getItens().get(0), "Outra resposta");
        } catch (RegraDeNegocioException esperado) {
            mudouFinalizada = true;
        }
        verificar(mudouFinalizada, "participacao finalizada nao recebe resposta");

        QuestaoObjetiva questao = objetiva(objetoEspecifico, 0);
        questao.aprovar();
        Simulado aberto = simuladoPublicadoCom(questao, "Simulado aberto do aluno");
        materia.getSimulados().add(aberto);
        Participacao participacao = aluno.criarParticipacao(aberto, new Date());
        aberto.adicionarParticipacao(participacao);

        boolean deOutro = false;
        try {
            simulados.responderObjetiva(monitor, participacao, questao, questao.getAlternativas().get(0));
        } catch (AcessoNegadoException esperado) {
            deOutro = true;
        }
        verificar(deOutro, "ninguem responde pela participacao de outro aluno");

        boolean alternativaDeFora = false;
        try {
            simulados.responderObjetiva(aluno, participacao, questao, objetiva(objetoEspecifico, 0).getAlternativas().get(0));
        } catch (DadoInvalidoException esperado) {
            alternativaDeFora = true;
        }
        verificar(alternativaDeFora, "alternativa de outra questao e recusada");

        boolean textoNaObjetiva = false;
        try {
            simulados.responderDiscursiva(aluno, participacao, questao, "Texto");
        } catch (DadoInvalidoException esperado) {
            textoNaObjetiva = true;
        }
        verificar(textoNaObjetiva, "questao objetiva nao recebe texto");

        testarRelatorioEPercepcao(simulados, participacao, aberto, finalizada, comDiscursiva);
    }

    private static void testarRelatorioEPercepcao(SimuladoAlunoController simulados, Participacao participacao,
            Simulado aberto, Participacao finalizada, Simulado comDiscursiva) {
        boolean percepcaoAntes = false;
        try {
            simulados.enviarPercepcao(aluno, participacao, 3, true, 3, "");
        } catch (RegraDeNegocioException esperado) {
            percepcaoAntes = true;
        }
        verificar(percepcaoAntes, "percepcao so depois de finalizar");

        boolean relatorioAntes = false;
        try {
            simulados.buscarRelatorio(aluno, aberto);
        } catch (RegraDeNegocioException esperado) {
            relatorioAntes = true;
        }
        verificar(relatorioAntes, "relatorio so depois de finalizar");

        boolean notaInvalida = false;
        try {
            simulados.enviarPercepcao(aluno, finalizada, 6, true, 3, "");
        } catch (DadoInvalidoException esperado) {
            notaInvalida = true;
        }
        verificar(notaInvalida, "dificuldade fora de 1 a 5 e recusada");
        verificar(simulados.buscarRelatorio(aluno, comDiscursiva) == finalizada, "o aluno ve o proprio relatorio");
    }

    private static void testarResultados() {
        ResultadosSimuladoController resultados = new ResultadosSimuladoController(banco);
        verificar(resultados.podeVerResultados(professor, materia), "professor da disciplina ve os resultados");
        verificar(resultados.podeVerResultados(monitor, materia), "monitor da disciplina ve os resultados");
        verificar(resultados.podeVerResultados(admin, materia), "administrador ve os resultados agregados");
        verificar(!resultados.podeVerResultados(aluno, materia), "aluno nao ve o painel da turma");
        boolean alunoViu = false;
        try {
            resultados.listarSimuladosComResultado(aluno, materia);
        } catch (AcessoNegadoException esperado) {
            alunoViu = true;
        }
        verificar(alunoViu, "aluno e recusado no painel");
        for (Simulado simulado : resultados.listarSimuladosComResultado(professor, materia)) {
            verificar(!simulado.isRascunho(), "o painel nao lista rascunho");
        }
        boolean discursivaNaDistribuicao = false;
        Simulado comDiscursiva = buscarSimulado("Simulado com discursiva");
        try {
            resultados.distribuicaoDasAlternativas(professor, materia, comDiscursiva, comDiscursiva.getItens().get(0));
        } catch (DadoInvalidoException esperado) {
            discursivaNaDistribuicao = true;
        }
        verificar(discursivaNaDistribuicao, "distribuicao so de questao objetiva");
        verificar(resultados.calcularParticipacao(professor, materia, comDiscursiva) == 100.0 / materia.getEstudantes().size(),
                "participacao: um dos alunos da disciplina finalizou");
    }

    private static void testarPlanoReforcoController() {
        PlanoReforcoController planos = new PlanoReforcoController(banco);
        QuestaoObjetiva questao = objetiva(objetoEspecifico, 0);
        questao.aprovar();
        Simulado diagnostico = simuladoPublicadoCom(questao, "Diagnostico da turma");
        materia.getSimulados().add(diagnostico);
        responderEFinalizar(diagnostico, questao, 1);
        verificar(planos.listarObjetosAbaixoDaMeta(diagnostico).contains(objetoEspecifico)
                && !planos.listarObjetosAbaixoDaMeta(diagnostico).contains(outroObjeto),
                "objeto com 0% de acertos aparece como abaixo da meta");

        boolean adminAbriu = false;
        try {
            planos.abrirPlano(admin, materia, diagnostico, objetoEspecifico, null, null, "Plano");
        } catch (AcessoNegadoException esperado) {
            adminAbriu = true;
        }
        verificar(adminAbriu, "administrador nao abre plano de reforco");

        boolean rascunho = false;
        try {
            planos.abrirPlano(professor, materia, buscarSimulado("Rascunho do teste"), objetoEspecifico, null, null, "Plano");
        } catch (RegraDeNegocioException esperado) {
            rascunho = true;
        }
        verificar(rascunho, "diagnostico precisa estar publicado");

        boolean semObjeto = false;
        try {
            planos.abrirPlano(professor, materia, diagnostico, outroObjeto, null, null, "Plano");
        } catch (RegraDeNegocioException esperado) {
            semObjeto = true;
        }
        verificar(semObjeto, "diagnostico precisa ter questao do objeto");

        testarVinculosDoPlano(planos, diagnostico);
    }

    private static void testarVinculosDoPlano(PlanoReforcoController planos, Simulado diagnostico) {
        boolean aulaDeFora = false;
        try {
            planos.abrirPlano(professor, materia, diagnostico, objetoEspecifico, new Aula("Fora", "01/04/2026", ""), null,
                    "Plano");
        } catch (RegraDeNegocioException esperado) {
            aulaDeFora = true;
        }
        verificar(aulaDeFora, "aula de outra disciplina e recusada");

        PlanoReforco aberto = new PlanoReforco(objetoEspecifico, null, null, diagnostico, "Plano aberto", new Date());
        aberto.setId(novoId());
        materia.getPlanos().add(aberto);
        boolean duplicado = false;
        try {
            planos.abrirPlano(professor, materia, diagnostico, objetoEspecifico, null, null, "Outro plano");
        } catch (RegraDeNegocioException esperado) {
            duplicado = true;
        }
        verificar(duplicado, "um plano aberto por objeto");

        boolean mesmoSimulado = false;
        try {
            planos.concluirPlano(professor, materia, aberto, diagnostico);
        } catch (RegraDeNegocioException esperado) {
            mesmoSimulado = esperado.getMessage().indexOf("diferente do diagnostico") >= 0;
        }
        verificar(mesmoSimulado && !aberto.isConcluido(), "reavaliacao diferente do diagnostico");

        verificar(planos.listarPlanos(monitor, materia).contains(aberto), "monitor da disciplina acompanha os planos");
        boolean alunoViu = false;
        try {
            planos.listarPlanos(aluno, materia);
        } catch (AcessoNegadoException esperado) {
            alunoViu = true;
        }
        verificar(alunoViu, "aluno nao ve os planos da turma");
    }

    private static void testarMetaDoPlano() {
        PlanoReforcoController planos = new PlanoReforcoController(banco);
        Simulado naMeta = simuladoComAcertos(5, 3, "Simulado com 60%");
        Simulado abaixo = simuladoComAcertos(7, 4, "Simulado com 57%");
        verificar(naMeta.mediaNos(naMeta.itensDoObjeto(outroObjeto)) == 60
                && !planos.listarObjetosAbaixoDaMeta(naMeta).contains(outroObjeto), "60% fica fora da sugestao de reforco");
        verificar(planos.listarObjetosAbaixoDaMeta(abaixo).contains(outroObjeto), "57% entra na sugestao de reforco");
    }

    private static Simulado simuladoComAcertos(int questoes, int acertos, String titulo) {
        Simulado simulado = new Simulado(titulo, FinalidadeSimulado.DIAGNOSTICO, new Date());
        simulado.setId(novoId());
        for (int i = 0; i < questoes; i++) {
            QuestaoObjetiva questao = objetiva(outroObjeto, 0);
            questao.aprovar();
            simulado.adicionarItem(questao);
        }
        simulado.publicar();
        Participacao participacao = aluno.criarParticipacao(simulado, new Date());
        simulado.adicionarParticipacao(participacao);
        for (int i = 0; i < questoes; i++) {
            ItemAvaliacao item = simulado.getItens().get(i);
            int escolhida = 1;
            if (i < acertos) {
                escolhida = 0;
            }
            participacao.responderObjetiva(item, item.getAlternativas().get(escolhida));
        }
        participacao.finalizar();
        return simulado;
    }

    private static void testarAulaComObjetos() {
        AulaController aulas = new AulaController(banco);
        Aula aula = materia.getAulas().get(0);
        boolean adminLigou = false;
        try {
            aulas.vincularObjeto(admin, materia, aula, objetoEspecifico);
        } catch (AcessoNegadoException esperado) {
            adminLigou = true;
        }
        verificar(adminLigou, "administrador nao liga objeto a aula");
        boolean semObjeto = false;
        try {
            aulas.vincularObjeto(professor, materia, aula, null);
        } catch (DadoInvalidoException esperado) {
            semObjeto = true;
        }
        verificar(semObjeto, "sem objeto escolhido e recusado");
        aula.getObjetos().add(objetoEspecifico);
        boolean repetido = false;
        try {
            aulas.vincularObjeto(professor, materia, aula, objetoEspecifico);
        } catch (RegraDeNegocioException esperado) {
            repetido = true;
        }
        verificar(repetido, "objeto ja ligado a aula e recusado");
        aula.getObjetos().remove(objetoEspecifico);
    }

    private static void testarPainelDoAdministrador() {
        PainelAdministradorController painel = new PainelAdministradorController(banco);
        int publicados = 0;
        for (Simulado simulado : materia.getSimulados()) {
            if (!simulado.isRascunho()) {
                publicados++;
            }
        }
        verificar(painel.contarSimuladosAplicados() == publicados, "painel conta os simulados aplicados");
        verificar(painel.contarPlanos(false) == 1 && painel.contarPlanos(true) == 0, "painel conta os planos abertos");
        verificar(painel.contarPlanosComGanhoMedido() == 0, "sem plano concluido, sem ganho medido");
    }

    private static QuestaoObjetiva objetiva(ObjetoConhecimento objeto, int indiceCorreta) {
        QuestaoObjetiva questao = new QuestaoObjetiva(professor, competenciaEspecifica, objeto, Dificuldade.MEDIO, "",
                "Enunciado da questao de teste", "");
        questao.setId(novoId());
        for (int i = 0; i < QuestaoObjetiva.ALTERNATIVAS; i++) {
            AlternativaItem alternativa = new AlternativaItem((char) ('A' + i), "Alternativa " + i, "Porque " + i,
                    i == indiceCorreta);
            alternativa.setId(novoId());
            questao.adicionarAlternativa(alternativa);
        }
        return questao;
    }

    private static QuestaoDiscursiva discursiva() {
        QuestaoDiscursiva questao = new QuestaoDiscursiva(professor, competenciaEspecifica, objetoEspecifico, Dificuldade.DIFICIL,
                "", "Explique a diferenca entre chave primaria e chave estrangeira.", "");
        questao.setId(novoId());
        return questao;
    }

    private static Simulado simuladoPublicadoCom(ItemAvaliacao item, String titulo) {
        Simulado simulado = new Simulado(titulo, FinalidadeSimulado.DIAGNOSTICO, new Date());
        simulado.setId(novoId());
        simulado.adicionarItem(item);
        simulado.publicar();
        return simulado;
    }

    private static void responderEFinalizar(Simulado simulado, ItemAvaliacao item, int alternativa) {
        Participacao participacao = aluno.criarParticipacao(simulado, new Date());
        simulado.adicionarParticipacao(participacao);
        participacao.responderObjetiva(item, item.getAlternativas().get(alternativa));
        participacao.finalizar();
    }

    private static Simulado buscarSimulado(String titulo) {
        for (Simulado simulado : materia.getSimulados()) {
            if (simulado.getTitulo().equals(titulo)) {
                return simulado;
            }
        }
        throw new AssertionError("FALHOU: simulado de teste nao encontrado: " + titulo);
    }

    private static HashMap<CriterioRubrica, Integer> notas(int compreensao, int dominio, int argumentacao, int clareza) {
        HashMap<CriterioRubrica, Integer> notas = new HashMap<>();
        notas.put(CriterioRubrica.COMPREENSAO, compreensao);
        notas.put(CriterioRubrica.DOMINIO_TECNICO, dominio);
        notas.put(CriterioRubrica.ARGUMENTACAO, argumentacao);
        notas.put(CriterioRubrica.CLAREZA, clareza);
        return notas;
    }

    private static String[] textos() {
        return new String[] {"a", "b", "c", "d", "e"};
    }

    private static boolean negouCadastro(BancoDeQuestoesController questoes, Usuario usuario) {
        try {
            questoes.cadastrarDiscursiva(usuario, materia, competenciaEspecifica, objetoEspecifico, Dificuldade.FACIL, "",
                    "Enunciado da questao discursiva", "");
            return false;
        } catch (AcessoNegadoException esperado) {
            return true;
        }
    }

    private static boolean recusa(ItemAvaliacao item) {
        try {
            item.aprovar();
            return false;
        } catch (MindDebugException esperado) {
            return !item.isAprovado();
        }
    }

    private static int novoId() {
        proximoId++;
        return proximoId;
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError("FALHOU: " + descricao);
        }
    }
}
