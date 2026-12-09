const form = document.getElementById('form');

form.addEventListener('submit', async ev => {
  ev.preventDefault();
  limparMensagem();

  const nome = document.getElementById('nome').value.trim();
  const login = document.getElementById('login').value.trim();
  const senha = document.getElementById('senha').value;

  if (senha !== document.getElementById('confirmar').value) {
    mostrarMensagem('As senhas não conferem.');
    return;
  }

  try {
    await api('/api/usuarios', 'POST', { nome, login, senha });
    form.reset();
    mostrarMensagem('Usuário cadastrado com sucesso! Agora é só voltar ao login.', 'sucesso');
  } catch (e) {
    mostrarMensagem(e.message);
  }
});