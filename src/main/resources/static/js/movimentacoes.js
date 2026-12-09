const form = document.getElementById('form');
const campoProduto = document.getElementById('produto');
const campoTipo = document.getElementById('tipo');
const campoQuantidade = document.getElementById('quantidade');
const textoEstoque = document.getElementById('estoque');

let produtos = [];

function mostrarEstoque() {
  const p = produtos.find(x => String(x.idProduto) === campoProduto.value);
  textoEstoque.textContent = p ? 'Estoque atual: ' + p.quantidade : '';
}

async function carregarProdutos() {
  const selecionado = campoProduto.value;
  try {
    produtos = await api('/api/produtos');
    campoProduto.replaceChildren();
    if (!produtos.length) {
      campoProduto.add(new Option('Nenhum produto cadastrado', ''));
    }
    produtos.forEach(p => campoProduto.add(new Option(p.nome, p.idProduto)));
    campoProduto.value = selecionado;
    if (!campoProduto.value && produtos.length) campoProduto.selectedIndex = 0;
    mostrarEstoque();
  } catch (e) {
    mostrarMensagem(e.message);
  }
}

form.addEventListener('submit', async ev => {
  ev.preventDefault();
  limparMensagem();

  if (!campoProduto.value) {
    mostrarMensagem('Selecione um produto.');
    return;
  }

  const corpo = {
    tipo: campoTipo.value,
    quantidade: Number(campoQuantidade.value),
    produto: { idProduto: Number(campoProduto.value) },
  };

  try {
    const mov = await api('/api/movimentacoes', 'POST', corpo);
    const verbo = mov.tipo === 'ENTRADA' ? 'Entrada' : 'Saída';
    mostrarMensagem(verbo + ' registrada com sucesso. Estoque atual de "' + mov.produto.nome + '": ' + mov.produto.quantidade + '.', 'sucesso');
    campoQuantidade.value = '';
    carregarProdutos();
  } catch (e) {
    mostrarMensagem(e.message);
  }
});

campoProduto.addEventListener('change', mostrarEstoque);
carregarProdutos();