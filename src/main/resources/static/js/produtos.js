const form = document.getElementById('form');
const campoNome = document.getElementById('nome');
const campoCategoria = document.getElementById('categoria');
const campoQuantidade = document.getElementById('quantidade');
const campoPreco = document.getElementById('preco');
const botaoSalvar = document.getElementById('salvar');
const botaoCancelar = document.getElementById('cancelar');
const campoTermo = document.getElementById('termo');
const tbody = document.querySelector('#tabela tbody');

let editando = null; 

async function carregarCategorias() {
  try {
    const lista = await api('/api/categorias');
    campoCategoria.replaceChildren();
    if (!lista.length) {
      campoCategoria.add(new Option('Cadastre uma categoria primeiro', ''));
      mostrarMensagem('Não há categorias. Cadastre uma na tela de Categorias antes de cadastrar produtos.');
      return;
    }
    lista.forEach(c => campoCategoria.add(new Option(c.nome, c.idCategoria)));
  } catch (e) {
    mostrarMensagem(e.message);
  }
}

async function carregar() {
  const nome = campoTermo.value.trim();
  try {
    const lista = await api('/api/produtos' + (nome ? '?nome=' + encodeURIComponent(nome) : ''));
    preencherTabela(tbody, lista, p => criarLinha(
      [p.idProduto, p.nome, p.categoria?.nome, p.quantidade, formatarMoeda(p.preco), p.usuario?.nome],
      [['Editar', () => editar(p)], ['Excluir', () => excluir(p), 'botao-perigo']]
    ), 7, 'Nenhum produto encontrado.');
  } catch (e) {
    mostrarMensagem(e.message);
  }
}

function voltarAoCadastro() {
  editando = null;
  form.reset();
  document.getElementById('titulo-form').textContent = 'Novo produto';
  botaoSalvar.textContent = 'Cadastrar';
  botaoCancelar.hidden = true;
  campoQuantidade.readOnly = false;
  document.getElementById('dica-quantidade').hidden = true;
}

function editar(p) {
  limparMensagem();
  editando = p;
  campoNome.value = p.nome;
  campoCategoria.value = p.categoria.idCategoria;
  campoQuantidade.value = p.quantidade;
  campoPreco.value = p.preco;
  campoQuantidade.readOnly = true;
  document.getElementById('dica-quantidade').hidden = false;
  document.getElementById('titulo-form').textContent = 'Alterar produto nº ' + p.idProduto;
  botaoSalvar.textContent = 'Alterar';
  botaoCancelar.hidden = false;
  campoNome.focus();
}

async function excluir(p) {
  if (!confirm('Excluir o produto "' + p.nome + '"?')) return;
  limparMensagem();
  try {
    await api('/api/produtos/' + p.idProduto, 'DELETE');
    if (editando && editando.idProduto === p.idProduto) voltarAoCadastro();
    mostrarMensagem('Produto excluído com sucesso.', 'sucesso');
    carregar();
  } catch (e) {
    mostrarMensagem(e.message); 
  }
}

form.addEventListener('submit', async ev => {
  ev.preventDefault();
  limparMensagem();

  const corpo = {
    nome: campoNome.value.trim(),
    quantidade: Number(campoQuantidade.value),
    preco: Number(campoPreco.value),
    categoria: { idCategoria: Number(campoCategoria.value) },
  };

  try {
    if (editando) {
      corpo.usuario = editando.usuario;
      await api('/api/produtos/' + editando.idProduto, 'PUT', corpo);
      mostrarMensagem('Produto alterado com sucesso.', 'sucesso');
    } else {
      await api('/api/produtos', 'POST', corpo); // o responsável é o usuário logado
      mostrarMensagem('Produto cadastrado com sucesso.', 'sucesso');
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
carregarCategorias();
carregar();