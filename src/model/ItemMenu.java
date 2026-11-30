package model;

/**
 * Funcionalidades que aparecem no menu lateral. Cada subclasse de Usuario
 * informa quais itens o seu perfil ve (polimorfismo, aula 1.6); a tela so monta os botoes.
 * Os itens gerais ficam sempre no menu; os da materia aparecem depois que uma disciplina e aberta.
 */
public enum ItemMenu {
    PAINEL_ADMINISTRADOR("Painel"),
    CURSOS("Cursos"),
    PERIODOS("Periodos letivos"),
    DISCIPLINAS("Gestao de disciplinas"),
    USUARIOS("Usuarios"),
    PERMISSOES("Permissoes"),
    ENTURMACAO("Enturmacao"),
    ABRIR_DISCIPLINA("Abrir disciplina"),

    DASHBOARD("Dashboard"),
    FEEDBACK("Feedback das aulas"),
    AULAS("Aulas"),
    MONITORES("Monitores"),
    GRUPOS("Grupos de estudo"),
    MONITORIA("Monitoria"),
    MATERIAIS("Materiais"),
    QUIZ_GERENCIAR("Quiz"),
    QUIZ_RESPONDER("Quiz"),
    QUIZ_RESULTADOS("Resultados do quiz"),
    CHAT_GERAL("Chat geral"),
    CHAT_EQUIPE("Chat da equipe"),
    CHATS_POR_AULA("Chats por aula");

    private String nome;

    ItemMenu(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
}
