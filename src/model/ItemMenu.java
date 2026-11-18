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
    MEUS_HORARIOS("Meus horarios"),

    DASHBOARD("Dashboard"),
    FEEDBACK("Feedback das aulas"),
    MINHAS_AULAS("Minhas aulas"),
    AULAS("Aulas"),
    MONITORES("Monitores"),
    HORARIOS_MONITORES("Horarios dos monitores"),
    GRUPOS("Grupos de estudo"),
    ATIVIDADES_GRUPOS("Atividades dos grupos"),
    MINHAS_ATIVIDADES("Minhas atividades"),
    GRUPOS_CONVERSAS("Grupos e conversas"),
    CANDIDATURA("Candidatura a monitoria"),
    MONITORIA("Monitoria"),
    MATERIAIS("Materiais"),
    BANCO_DE_QUESTOES("Banco de questoes"),
    SIMULADOS("Simulados ENADE"),
    RESULTADOS_SIMULADOS("Resultados dos simulados"),
    PLANOS_REFORCO("Planos de reforco"),
    MEUS_SIMULADOS("Simulados ENADE"),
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
