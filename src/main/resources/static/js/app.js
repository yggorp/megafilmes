'use strict';

/* ---------- utilitarios ---------- */
const $ = (seletor, raiz = document) => raiz.querySelector(seletor);

let usuario = { login: '', admin: false };

async function api(caminho, opcoes = {}) {
  const resposta = await fetch('/api' + caminho, {
    headers: { 'Content-Type': 'application/json' },
    credentials: 'same-origin',
    ...opcoes
  });
  if (resposta.status === 401) {
    window.location.href = '/login.html';
    throw new Error('Sessao expirada');
  }
  if (resposta.status === 403) {
    throw new Error('Voce nao tem permissao para esta operacao.');
  }
  if (!resposta.ok) {
    let mensagem = 'Erro inesperado (' + resposta.status + ')';
    try {
      const corpo = await resposta.json();
      if (corpo.erro) mensagem = corpo.erro;
    } catch (e) { /* corpo vazio */ }
    throw new Error(mensagem);
  }
  return resposta.status === 204 ? null : resposta.json();
}

/* Cria elementos usando textContent, evitando injecao de HTML. */
function celula(texto, classe) {
  const td = document.createElement('td');
  td.textContent = texto == null ? '' : String(texto);
  if (classe) td.className = classe;
  return td;
}

function botao(texto, aoClicar, classe) {
  const b = document.createElement('button');
  b.type = 'button';
  b.textContent = texto;
  if (classe) b.className = classe;
  b.addEventListener('click', aoClicar);
  return b;
}

function dinheiro(valor) {
  return Number(valor || 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

function dataBr(iso) {
  if (!iso) return '';
  const [a, m, d] = iso.split('-');
  return d + '/' + m + '/' + a;
}

let temporizador;
function aviso(texto, erro = false) {
  const el = $('#mensagem');
  el.textContent = texto;
  el.className = 'mensagem' + (erro ? ' erro' : '');
  el.hidden = false;
  clearTimeout(temporizador);
  temporizador = setTimeout(() => { el.hidden = true; }, 5000);
}

async function executar(acao) {
  try {
    await acao();
  } catch (e) {
    aviso(e.message, true);
  }
}

function dadosDoFormulario(form) {
  const dados = Object.fromEntries(new FormData(form).entries());
  return dados;
}

/* ---------- navegacao entre abas ---------- */
function mostrarAba(nome) {
  document.querySelectorAll('.aba').forEach(s => { s.hidden = s.id !== 'aba-' + nome; });
  document.querySelectorAll('#menu button').forEach(b => {
    b.classList.toggle('ativo', b.dataset.aba === nome);
  });
  if (nome === 'filmes') executar(carregarFilmes);
  if (nome === 'clientes') executar(carregarClientes);
  if (nome === 'locacoes') executar(prepararLocacoes);
  if (nome === 'relatorios') executar(carregarMaisLocados);
}

/* ---------- filmes ---------- */
async function carregarFilmes() {
  const form = $('#busca-filmes');
  const params = new URLSearchParams();
  if (form.titulo.value.trim()) params.set('titulo', form.titulo.value.trim());
  else if (form.genero.value.trim()) params.set('genero', form.genero.value.trim());
  const filmes = await api('/filmes' + (params.toString() ? '?' + params : ''));

  const corpo = $('#tabela-filmes tbody');
  corpo.replaceChildren();
  filmes.forEach(f => {
    const tr = document.createElement('tr');
    tr.append(celula(f.titulo), celula(f.genero), celula(f.anoLancamento),
      celula(dinheiro(f.valorDiaria)), celula(f.copiasDisponiveis + ' / ' + f.copiasTotal));
    const acoes = celula('', 'acoes');
    if (usuario.admin) {
      acoes.append(
        botao('Editar', () => editarFilme(f)),
        botao('Excluir', () => excluirFilme(f), 'perigo'));
    }
    tr.append(acoes);
    corpo.append(tr);
  });
}

function editarFilme(f) {
  const form = $('#form-filme');
  ['id', 'titulo', 'genero', 'anoLancamento', 'valorDiaria', 'copiasTotal']
    .forEach(campo => { form.elements[campo].value = f[campo]; });
  form.scrollIntoView({ behavior: 'smooth' });
}

function excluirFilme(f) {
  if (!window.confirm('Excluir o filme "' + f.titulo + '"?')) return;
  executar(async () => {
    await api('/filmes/' + f.id, { method: 'DELETE' });
    aviso('Filme excluido.');
    await carregarFilmes();
  });
}

/* ---------- clientes ---------- */
async function carregarClientes() {
  const nome = $('#busca-clientes').nome.value.trim();
  const clientes = await api('/clientes' + (nome ? '?nome=' + encodeURIComponent(nome) : ''));
  const corpo = $('#tabela-clientes tbody');
  corpo.replaceChildren();
  clientes.forEach(c => {
    const tr = document.createElement('tr');
    tr.append(celula(c.nome), celula(c.cpf), celula(c.email), celula(c.telefone));
    const acoes = celula('', 'acoes');
    acoes.append(botao('Editar', () => editarCliente(c)));
    if (usuario.admin) {
      acoes.append(botao('Excluir', () => excluirCliente(c), 'perigo'));
    }
    tr.append(acoes);
    corpo.append(tr);
  });
}

function editarCliente(c) {
  const form = $('#form-cliente');
  ['id', 'nome', 'cpf', 'email', 'telefone']
    .forEach(campo => { form.elements[campo].value = c[campo] || ''; });
  form.scrollIntoView({ behavior: 'smooth' });
}

function excluirCliente(c) {
  if (!window.confirm('Excluir o cliente "' + c.nome + '"?')) return;
  executar(async () => {
    await api('/clientes/' + c.id, { method: 'DELETE' });
    aviso('Cliente excluido.');
    await carregarClientes();
  });
}

/* ---------- locacoes ---------- */
async function prepararLocacoes() {
  const [clientes, filmes] = await Promise.all([api('/clientes'), api('/filmes')]);
  const selCliente = $('#form-locacao').clienteId;
  const selFilme = $('#form-locacao').filmeId;
  selCliente.replaceChildren(new Option('Selecione o cliente', ''));
  clientes.forEach(c => selCliente.add(new Option(c.nome + ' (' + c.cpf + ')', c.id)));
  selFilme.replaceChildren(new Option('Selecione o filme', ''));
  filmes.filter(f => f.copiasDisponiveis > 0)
    .forEach(f => selFilme.add(new Option(f.titulo + ' - ' + dinheiro(f.valorDiaria) + '/dia', f.id)));
  await carregarLocacoes();
}

async function carregarLocacoes() {
  const filtro = $('#filtro-locacoes').value;
  let caminho = '/locacoes';
  if (filtro === 'ATRASADAS') caminho = '/locacoes/atrasadas';
  else if (filtro) caminho += '?status=' + filtro;
  const locacoes = await api(caminho);
  const hoje = new Date().toISOString().slice(0, 10);

  const corpo = $('#tabela-locacoes tbody');
  corpo.replaceChildren();
  locacoes.forEach(l => {
    const atrasada = l.status === 'ABERTA' && l.dataPrevistaDevolucao < hoje;
    const tr = document.createElement('tr');
    tr.append(celula(l.id), celula(l.cliente.nome), celula(l.filme.titulo),
      celula(dataBr(l.dataLocacao)), celula(dataBr(l.dataPrevistaDevolucao)),
      celula(dataBr(l.dataDevolucao)), celula(dinheiro(l.valorTotal)), celula(dinheiro(l.multa)));

    const tdStatus = document.createElement('td');
    const etiqueta = document.createElement('span');
    const rotulo = atrasada ? 'ATRASADA' : l.status;
    etiqueta.className = 'etiqueta ' + rotulo;
    etiqueta.textContent = rotulo;
    tdStatus.append(etiqueta);
    tr.append(tdStatus);

    const acoes = celula('', 'acoes');
    if (l.status === 'ABERTA') acoes.append(botao('Devolver', () => devolver(l)));
    tr.append(acoes);
    corpo.append(tr);
  });
}

function devolver(l) {
  executar(async () => {
    const resultado = await api('/locacoes/' + l.id + '/devolucao', { method: 'POST' });
    const multa = Number(resultado.multa);
    aviso(multa > 0
      ? 'Devolucao registrada com multa de ' + dinheiro(multa) + '.'
      : 'Devolucao registrada sem multa.');
    await prepararLocacoes();
  });
}

/* ---------- relatorios ---------- */
async function carregarMaisLocados() {
  const lista = await api('/relatorios/mais-locados?limite=5');
  const corpo = $('#tabela-mais-locados tbody');
  corpo.replaceChildren();
  lista.forEach((item, i) => {
    const tr = document.createElement('tr');
    tr.append(celula(i + 1), celula(item.titulo), celula(item.totalLocacoes));
    corpo.append(tr);
  });
  if (lista.length === 0) {
    const tr = document.createElement('tr');
    const td = celula('Ainda nao ha locacoes registradas.');
    td.colSpan = 3;
    tr.append(td);
    corpo.append(tr);
  }
}

/* ---------- inicializacao ---------- */
function ligarEventos() {
  document.querySelectorAll('#menu button').forEach(b => {
    b.addEventListener('click', () => mostrarAba(b.dataset.aba));
  });

  $('#busca-filmes').addEventListener('submit', e => { e.preventDefault(); executar(carregarFilmes); });
  $('#limpar-filmes').addEventListener('click', () => { $('#busca-filmes').reset(); executar(carregarFilmes); });
  $('#cancelar-filme').addEventListener('click', () => $('#form-filme').reset());
  $('#form-filme').addEventListener('submit', e => {
    e.preventDefault();
    executar(async () => {
      const form = e.target;
      const d = dadosDoFormulario(form);
      const corpo = JSON.stringify({
        titulo: d.titulo, genero: d.genero,
        anoLancamento: Number(d.anoLancamento),
        valorDiaria: Number(d.valorDiaria),
        copiasTotal: Number(d.copiasTotal)
      });
      if (d.id) await api('/filmes/' + d.id, { method: 'PUT', body: corpo });
      else await api('/filmes', { method: 'POST', body: corpo });
      form.reset(); // tambem limpa o campo oculto "id"
      aviso('Filme salvo.');
      await carregarFilmes();
    });
  });

  $('#busca-clientes').addEventListener('submit', e => { e.preventDefault(); executar(carregarClientes); });
  $('#limpar-clientes').addEventListener('click', () => { $('#busca-clientes').reset(); executar(carregarClientes); });
  $('#cancelar-cliente').addEventListener('click', () => $('#form-cliente').reset());
  $('#form-cliente').addEventListener('submit', e => {
    e.preventDefault();
    executar(async () => {
      const form = e.target;
      const d = dadosDoFormulario(form);
      const corpo = JSON.stringify({ nome: d.nome, cpf: d.cpf, email: d.email || null, telefone: d.telefone || null });
      if (d.id) await api('/clientes/' + d.id, { method: 'PUT', body: corpo });
      else await api('/clientes', { method: 'POST', body: corpo });
      form.reset(); // tambem limpa o campo oculto "id"
      aviso('Cliente salvo.');
      await carregarClientes();
    });
  });

  $('#form-locacao').addEventListener('submit', e => {
    e.preventDefault();
    executar(async () => {
      const d = dadosDoFormulario(e.target);
      const locacao = await api('/locacoes', {
        method: 'POST',
        body: JSON.stringify({ clienteId: Number(d.clienteId), filmeId: Number(d.filmeId), dias: Number(d.dias) })
      });
      aviso('Locacao registrada. Total: ' + dinheiro(locacao.valorTotal) +
        '. Devolucao ate ' + dataBr(locacao.dataPrevistaDevolucao) + '.');
      await prepararLocacoes();
    });
  });
  $('#filtro-locacoes').addEventListener('change', () => executar(carregarLocacoes));

  $('#form-faturamento').addEventListener('submit', e => {
    e.preventDefault();
    executar(async () => {
      const d = dadosDoFormulario(e.target);
      const r = await api('/relatorios/faturamento?inicio=' + d.inicio + '&fim=' + d.fim);
      const corpo = $('#tabela-faturamento tbody');
      corpo.replaceChildren();
      const tr = document.createElement('tr');
      tr.append(celula(r.quantidadeLocacoes), celula(dinheiro(r.valorLocacoes)),
        celula(dinheiro(r.valorMultas)), celula(dinheiro(r.total)));
      corpo.append(tr);
      $('#tabela-faturamento').hidden = false;
    });
  });
}

async function iniciar() {
  usuario = await api('/me');
  $('#usuario-nome').textContent = usuario.login + (usuario.admin ? ' (administrador)' : ' (atendente)');
  // Controles exclusivos do administrador ficam ocultos para o atendente.
  document.querySelectorAll('.admin-only').forEach(el => { el.hidden = !usuario.admin; });
  $('#menu-relatorios').hidden = !usuario.admin;
  ligarEventos();
  mostrarAba('filmes');
}

iniciar().catch(e => aviso(e.message, true));
