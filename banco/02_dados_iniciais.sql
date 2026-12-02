/* =====================================================================
   PROJETO INTEGRADOR - TestaFácil
   Script 2 de 2: dados iniciais para teste (rodar depois do 01_criar_banco.sql).

   As datas são calculadas a partir do momento em que o script roda (NOW()),
   para o Painel sempre mostrar execuções "de hoje" e "de ontem".
   As senhas são gravadas com SHA2(..., 256), o mesmo hash que o Java usa.

   Usuários para entrar no sistema (e-mail / senha):
     ana@testafacil.com      / admin789  Administrador
     jhenifer@testafacil.com / qa1234    Analista de QA
     marcos@testafacil.com   / qa5678    Analista de QA
     luana@testafacil.com    / dev456    Desenvolvedor
     rafael@testafacil.com   / dev123    Desenvolvedor
     carlos@testafacil.com   / dev789    Desenvolvedor INATIVO (o login é recusado)
   ===================================================================== */

USE db_testafacil;

INSERT INTO usuario (id, nome, email, senha_hash, perfil, ativo) VALUES
 (1, 'Ana Oliveira',    'ana@testafacil.com',      SHA2('admin789', 256), 'ADMINISTRADOR', TRUE),
 (2, 'Jhenifer Christ', 'jhenifer@testafacil.com', SHA2('qa1234', 256),   'ANALISTA_QA',   TRUE),
 (3, 'Marcos QA',       'marcos@testafacil.com',   SHA2('qa5678', 256),   'ANALISTA_QA',   TRUE),
 (4, 'Luana Dev',       'luana@testafacil.com',    SHA2('dev456', 256),   'DESENVOLVEDOR', TRUE),
 (5, 'Carlos Silva',    'carlos@testafacil.com',   SHA2('dev789', 256),   'DESENVOLVEDOR', FALSE),
 (6, 'Rafael Lima',     'rafael@testafacil.com',   SHA2('dev123', 256),   'DESENVOLVEDOR', TRUE);

INSERT INTO projeto (id, nome, descricao, ativo) VALUES
 (1, 'Loja Virtual',       'E-commerce da empresa',    TRUE),
 (2, 'App Mobile',         'Aplicativo Android e iOS', TRUE),
 (3, 'Portal do Parceiro', 'Área de revendedores',     TRUE),
 (4, 'Sistema Antigo',     'Desativado em 2025',       FALSE);

INSERT INTO caso_teste (id, codigo, titulo, pre_condicao, passos, resultado_esperado, prioridade, projeto_id, autor_id, ativo) VALUES
 (1,  'CT-001', 'Login com dados válidos', 'Usuário cadastrado e ativo',
      'Abrir a tela de login\nInformar e-mail e senha válidos\nClicar em Entrar',
      'Usuário é direcionado para a página inicial com o nome no topo', 'ALTA', 1, 2, TRUE),
 (2,  'CT-002', 'Adicionar produto ao carrinho', 'Usuário logado',
      'Abrir a página de um produto\nClicar em Adicionar ao carrinho\nAbrir o carrinho',
      'Produto aparece no carrinho com o preço correto', 'ALTA', 1, 2, TRUE),
 (3,  'CT-003', 'Pagamento com Pix', 'Carrinho com 1 produto',
      'Clicar em Finalizar compra\nEscolher a forma de pagamento Pix\nClicar em Gerar QR Code',
      'QR Code do Pix é exibido com o valor total do pedido', 'MEDIA', 1, 2, TRUE),
 (4,  'CT-004', 'Recuperar senha', 'Usuário cadastrado',
      'Clicar em Esqueci minha senha\nInformar o e-mail cadastrado\nClicar em Enviar',
      'Mensagem "Enviamos um link para o seu e-mail" e e-mail recebido em até 5 minutos', 'BAIXA', 1, 1, TRUE),
 (5,  'CT-005', 'Calcular frete por CEP', 'Produto aberto na tela',
      'Informar o CEP 89010-000\nClicar em Calcular',
      'Valor e prazo de entrega são exibidos para cada transportadora', 'MEDIA', 1, 3, TRUE),
 (6,  'CT-006', 'Aplicar cupom expirado', 'Carrinho com produto',
      'Abrir o carrinho\nInformar o cupom VERAO24 (vencido)\nClicar em Aplicar',
      'Mensagem "Cupom expirado" e o total não muda', 'MEDIA', 1, 3, TRUE),
 (7,  'CT-007', 'Cupom de desconto', 'Carrinho com produto de R$ 100,00',
      'Abrir o carrinho\nInformar o cupom DESC10\nClicar em Aplicar',
      'Total muda para R$ 90,00 e aparece "Cupom aplicado"', 'ALTA', 1, 3, TRUE),
 (8,  'CT-008', 'Excluir item do carrinho', 'Carrinho com 2 produtos',
      'Abrir o carrinho\nClicar no ícone de lixeira do primeiro produto\nConfirmar a exclusão',
      'Produto sai do carrinho e o total é recalculado', 'BAIXA', 1, 2, TRUE),
 (9,  'CT-009', 'Finalizar compra com cartão de crédito', 'Usuário logado e com 1 produto no carrinho',
      'Clicar em Finalizar compra\nInformar os dados do cartão de teste\nClicar em Pagar',
      'Pedido criado e tela de confirmação exibida com o número do pedido', 'ALTA', 1, 2, TRUE),
 (10, 'CT-010', 'Buscar produto sem acento', NULL,
      'Digitar "tenis" na busca\nPressionar Enter',
      'Produtos com "Tênis" no nome aparecem no resultado', 'MEDIA', 1, 3, TRUE),
 (11, 'CT-001', 'Login com biometria', 'Biometria cadastrada no aparelho',
      'Abrir o app\nTocar em Entrar com biometria\nEncostar o dedo no leitor',
      'App abre na tela inicial sem pedir senha', 'ALTA', 2, 2, TRUE),
 (12, 'CT-002', 'Notificação de pedido enviado', 'Pedido pago',
      'Mudar o pedido para Enviado no sistema da loja\nAguardar 1 minuto',
      'Notificação "Seu pedido foi enviado" chega no celular', 'MEDIA', 2, 2, TRUE),
 (13, 'CT-003', 'Modo escuro', NULL,
      'Abrir Configurações\nAtivar Modo escuro',
      'Todas as telas ficam com fundo escuro e texto legível', 'BAIXA', 2, 3, TRUE),
 (14, 'CT-001', 'Cadastro de revendedor', 'CNPJ válido',
      'Abrir Novo revendedor\nPreencher CNPJ, razão social e e-mail\nClicar em Salvar',
      'Revendedor aparece na lista com situação Pendente de aprovação', 'ALTA', 3, 3, TRUE),
 (15, 'CT-002', 'Relatório de comissões', 'Revendedor com vendas no mês',
      'Abrir Relatórios\nEscolher Comissões do mês\nClicar em Gerar',
      'Relatório mostra cada venda e o total da comissão', 'MEDIA', 3, 3, TRUE),
 (16, 'CT-001', 'Emitir nota fiscal', 'Pedido faturado',
      'Abrir o pedido\nClicar em Emitir NF',
      'Nota fiscal gerada em PDF', 'MEDIA', 4, 2, TRUE);

-- Execuções (o bug_id é preenchido depois que os bugs existem)
INSERT INTO execucao (id, caso_teste_id, testador_id, resultado, observacao, data_hora) VALUES
 (1,  16, 2, 'PASSOU',    NULL, NOW() - INTERVAL 57600 MINUTE),
 (2,   1, 2, 'PASSOU',    NULL, NOW() - INTERVAL 8640 MINUTE),
 (3,   3, 2, 'PASSOU',    NULL, NOW() - INTERVAL 7200 MINUTE),
 (4,  14, 3, 'PASSOU',    NULL, NOW() - INTERVAL 5760 MINUTE),
 (5,   2, 2, 'FALHOU',    'Produto entra no carrinho com preço R$ 0,00', NOW() - INTERVAL 4620 MINUTE),
 (6,   7, 3, 'FALHOU',    'Total continua R$ 100,00 e aparece "Cupom inválido" para cupom válido', NOW() - INTERVAL 3120 MINUTE),
 (7,   5, 3, 'PASSOU',    NULL, NOW() - INTERVAL 3000 MINUTE),
 (8,   6, 3, 'PASSOU',    NULL, NOW() - INTERVAL 2970 MINUTE),
 (9,  11, 2, 'PASSOU',    NULL, NOW() - INTERVAL 1740 MINUTE),
 (10, 12, 2, 'FALHOU',    'Notificação não chega no iOS; no Android chega', NOW() - INTERVAL 1680 MINUTE),
 (11,  1, 2, 'PASSOU',    NULL, NOW() - INTERVAL 1620 MINUTE),
 (12,  8, 2, 'PASSOU',    NULL, NOW() - INTERVAL 1560 MINUTE),
 (13, 10, 3, 'FALHOU',    'Busca por "tenis" não encontra nenhum produto', NOW() - INTERVAL 120 MINUTE),
 (14,  2, 2, 'PASSOU',    NULL, NOW() - INTERVAL 50 MINUTE),
 (15,  3, 2, 'BLOQUEADO', 'Ambiente de pagamento Pix fora do ar', NOW() - INTERVAL 40 MINUTE);

INSERT INTO bug (id, titulo, descricao, prioridade, status, data_registro, projeto_id, execucao_id, relator_id, responsavel_id) VALUES
 (1, 'Falha em CT-002 - Adicionar produto ao carrinho',
     'Esperado: Produto aparece no carrinho com o preço correto\nObtido: Produto entra no carrinho com preço R$ 0,00',
     'ALTA', 'FECHADO', NOW() - INTERVAL 4620 MINUTE, 1, 5, 2, 4),
 (2, 'Falha em CT-007 - Cupom de desconto',
     'Esperado: Total muda para R$ 90,00 e aparece "Cupom aplicado"\nObtido: Total continua R$ 100,00 e aparece "Cupom inválido" para cupom válido',
     'ALTA', 'RESOLVIDO', NOW() - INTERVAL 3120 MINUTE, 1, 6, 3, 4),
 (3, 'Falha em CT-002 - Notificação de pedido enviado',
     'Esperado: Notificação "Seu pedido foi enviado" chega no celular\nObtido: Notificação não chega no iOS; no Android chega',
     'MEDIA', 'EM_CORRECAO', NOW() - INTERVAL 1680 MINUTE, 2, 10, 2, 4),
 (4, 'Falha em CT-010 - Buscar produto sem acento',
     'Esperado: Produtos com "Tênis" no nome aparecem no resultado\nObtido: Busca por "tenis" não encontra nenhum produto',
     'MEDIA', 'ABERTO', NOW() - INTERVAL 120 MINUTE, 1, 13, 3, NULL);

-- Liga cada execução ao bug que ela abriu ou fechou
UPDATE execucao SET bug_id = 1 WHERE id IN (5, 14);
UPDATE execucao SET bug_id = 2 WHERE id = 6;
UPDATE execucao SET bug_id = 3 WHERE id = 10;
UPDATE execucao SET bug_id = 4 WHERE id = 13;

INSERT INTO evento_bug (bug_id, titulo, detalhe, usuario_id, data_hora) VALUES
 (1, 'Aberto',                 'CT-002 falhou',  2, NOW() - INTERVAL 4620 MINUTE),
 (1, 'Responsável: Luana Dev', 'atribuído',      1, NOW() - INTERVAL 4560 MINUTE),
 (1, 'Em Correção',            NULL,             4, NOW() - INTERVAL 4440 MINUTE),
 (1, 'Resolvido',              NULL,             4, NOW() - INTERVAL 3240 MINUTE),
 (1, 'Fechado',                'reteste passou', 2, NOW() - INTERVAL 50 MINUTE),
 (2, 'Aberto',                 'CT-007 falhou',  3, NOW() - INTERVAL 3120 MINUTE),
 (2, 'Responsável: Luana Dev', 'atribuído',      3, NOW() - INTERVAL 3090 MINUTE),
 (2, 'Em Correção',            NULL,             4, NOW() - INTERVAL 1860 MINUTE),
 (2, 'Resolvido',              NULL,             4, NOW() - INTERVAL 1500 MINUTE),
 (3, 'Aberto',                 'CT-002 falhou',  2, NOW() - INTERVAL 1680 MINUTE),
 (3, 'Responsável: Luana Dev', 'atribuído',      2, NOW() - INTERVAL 1650 MINUTE),
 (3, 'Em Correção',            NULL,             4, NOW() - INTERVAL 180 MINUTE),
 (4, 'Aberto',                 'CT-010 falhou',  3, NOW() - INTERVAL 120 MINUTE);
