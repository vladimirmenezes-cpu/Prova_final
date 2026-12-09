const form = document.getElementById('form');
const campoNome = document.getElementById('nome');
const campoDescricao = document.getElementById('descricao');
const botaoSalvar = document.getElementById('salvar');
const botaoCancelar = document.getElementById('cancelar');
const campoTermo = document.getElementById('termo');
const tbody = document.querySelector('#tabela tbody');

let editandoId = null; 

async function carregar() {
  const nome = campoTermo.value.trim();
  try {
    const lista = await api('/api/categorias' + (nome ? '?nome=' + encodeURIComponent(nome) : ''));
    preencherTabela(tbody, lista, c => criarLinha(
      [c.idCategoria, c.nome, c.descricao],
      [['Editar', () => editar(c)], ['Excluir', () => excluir(c), 'botao-perigo']]
    ), 4, 'Nenhuma categoria encontrada.');
  } catch (e) {
    mostrarMensagem(e.message);
  }
}

function voltarAoCadastro() {
  editandoId = null;
  form.reset();
  document.getElementById('titulo-form').textContent = 'Nova categoria';
  botaoSalvar.textContent = 'Cadastrar';
  botaoCancelar.hidden = true;
}

function editar(c) {
  limparMensagem();
  editandoId = c.idCategoria;
  campoNome.value = c.nome;
  campoDescricao.value = c.descricao ?? '';
  document.getElementById('titulo-form').textContent = 'Alterar categoria nº ' + c.idCategoria;
  botaoSalvar.textContent = 'Alterar';
  botaoCancelar.hidden = false;
  campoNome.focus();
}

async function excluir(c) {
  if (!confirm('Excluir a categoria "' + c.nome + '"?')) return;
  limparMensagem();
  try {
    await api('/api/categorias/' + c.idCategoria, 'DELETE');
    if (editandoId === c.idCategoria) voltarAoCadastro();
    mostrarMensagem('Categoria excluída com sucesso.', 'sucesso');
    carregar();
  } catch (e) {
    mostrarMensagem(e.message); 
  }
}

form.addEventListener('submit', async ev => {
  ev.preventDefault();
  limparMensagem();
  const corpo = { nome: campoNome.value.trim(), descricao: campoDescricao.value.trim() };
  try {
    if (editandoId) {
      await api('/api/categorias/' + editandoId, 'PUT', corpo);
      mostrarMensagem('Categoria alterada com sucesso.', 'sucesso');
    } else {
      await api('/api/categorias', 'POST', corpo);
      mostrarMensagem('Categoria cadastrada com sucesso.', 'sucesso');
    }
    voltarAoCadastro();
    carregar();
  } catch (e) {
    mostrarMensagem(e.message);
  }
});

botaoCancelar.addEventListener('click', () => { limparMensagem(); voltarAoCadastro(); });
document.getElementById('busca').addEventListener('submit', ev => { ev.preventDefault(); limparMensagem(); carregar(); });
document.getElementById('limpar').addEventListener('click', () => { campoTermo.value = ''; limparMensagem(); carregar(); });

carregar();