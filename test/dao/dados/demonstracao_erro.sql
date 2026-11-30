-- Primeira linha ignorada.

INSERT INTO cursos (nome,sigla,area,carga_horaria,coordenador)
VALUES ('Teste de rollback','TESTE_CARGA','Teste',60,'Teste');
INSERT INTO tabela_inexistente_da_carga (nome) VALUES ('Falha intencional');
