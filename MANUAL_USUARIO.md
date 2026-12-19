# Manual Básico de Utilização — Karaokê Pro (Android)

Bem-vindo ao **Karaokê Pro**, uma central profissional de gerenciamento e reprodução de karaokê para Android, projetada para operar **100% offline** em festas, bares, igrejas, eventos e residências, otimizada para celulares e tablets (especialmente em modo paisagem) e com suporte a segunda tela/TV via HDMI.

---

## 1. Instalação do Aplicativo (APK)

1. Copie o arquivo `KaraokePro.apk` (localizado na pasta `releases/KaraokePro.apk` ou `app/build/outputs/apk/release/app-release.apk`) para o seu celular ou tablet Android.
2. Toque no arquivo APK usando o gerenciador de arquivos do aparelho.
3. Caso solicitado, habilite **Instalar apps de fontes desconhecidas** para o gerenciador de arquivos.
4. Conclua a instalação e abra o aplicativo **Karaokê Pro**.

---

## 2. Importação das Músicas (Armazenamento Interno e Cartão SD)

1. Acesse a aba **Biblioteca** no menu lateral (modo paisagem/tablet) ou inferior (celular).
2. Escolha uma das três formas de importação:
   - **Importar Pasta / SD**: selecione uma pasta inteira (memória interna ou cartão SD). Todas as subpastas serão escaneadas automaticamente — ideal para importar milhares de músicas de uma só vez.
   - **Selecionar Arquivos**: escolha um ou vários arquivos individualmente.
   - **Escanear Aparelho**: solicita permissão moderna de mídia do Android e localiza automaticamente áudios e vídeos no armazenamento interno e cartão SD.
3. **Formatos suportados**: `MP3`, `MP4`, `MKV`, `AVI`, `WAV`, `FLAC`, `M4A`, `OGG`, `WEBM`, `MOV`, `3GP`, `WMV`, `MPG` e outros formatos compatíveis com o Android.
   - *Dica*: se uma música em áudio (`MP3`/`FLAC`/`WAV`) possuir um arquivo de letra sincronizada `.lrc` com o mesmo nome na mesma pasta, o aplicativo sincronizará a letra automaticamente no palco!
4. **Duplicadas**: arquivos repetidos são detectados e ignorados automaticamente.
5. **Persistência**: toda a biblioteca fica salva localmente no banco de dados SQLite/Room — não é preciso importar novamente ao fechar e abrir o aplicativo.

---

## 3. Numeração Automática e Permanente

- Cada música importada recebe automaticamente um número exclusivo (`001`, `002`, `003`, ..., `10000`).
- **A numeração nunca repete e nunca muda**: mesmo que novas músicas sejam adicionadas ou antigas sejam removidas, os números já atribuídos permanecem exatamente os mesmos — preservando qualquer catálogo impresso.

---

## 4. Separação Automática por Ritmos e Categorias

- Durante a importação, o classificador inteligente offline analisa metadados (tags ID3/vídeo, ano), nome das pastas, artista e título para separar as músicas em categorias como **Sertanejo**, **Forró**, **Piseiro**, **Pagode**, **Samba**, **Gospel**, **Rock**, **Pop nacional**, **Pop internacional**, **Funk**, **Axé**, **MPB**, **Românticas**, **Anos 80**, **Anos 90**, **Anos 2000**, **Internacionais** e **Outros**.
- **Classificação segura**: quando não houver informações suficientes, a música é colocada automaticamente em **"Não identificado"** (o app não chuta ritmos aleatoriamente).
- **Múltiplas categorias e correção manual**: na aba **Biblioteca**, toque no ícone de lápis (**Editar**) em qualquer música para corrigir título/artista e marcar uma ou várias categorias simultaneamente.
- **Criar novas categorias**: na aba **Categorias**, toque em **Nova Categoria** para criar ritmos personalizados com cor própria.

---

## 5. Pesquisa Rápida e Seleção de Músicas

Na tela **Início** (ou **Biblioteca**), você pode escolher músicas de duas formas:

1. **Por Número**: digite o número no campo grande ou teclado numérico (ex.: `001` ou `1`). O aplicativo exibe imediatamente o nome da música encontrada. Opcionalmente informe o **Nome do Cantor** e toque em **ADICIONAR À FILA** (ou **TOCAR** para reproduzir imediatamente).
2. **Por Nome / Artista / Ritmo**: digite no campo de pesquisa em tempo real — não precisa de acentos nem digitar palavras completas (ex.: `evidencias`, `chitaozinho`, `anna jul`, `pagode`).

---

## 6. Fila de Espera Independente

- **Escolha sem interromper quem está cantando**: enquanto uma música toca, continue digitando novos números ou pesquisando na biblioteca. Cada nova escolha entra automaticamente na fila de espera.
- **Transição automática**: assim que a música atual termina, a próxima da fila começa automaticamente.
- Na aba **Fila** (ou no painel lateral dentro do player em tela cheia):
  - Veja quem é o próximo em destaque (**A SEGUIR**) e o total de músicas aguardando.
  - **Reorganize a ordem**: segure e arraste um item ou use as setas **↑ / ↓**.
  - **Tocar agora** (ícone ▶): inicia aquela música imediatamente sem apagar o restante da fila.
  - **Remover** (✕) ou **Limpar Fila**.
  - **Modos de repetição**: alternar entre *Desligado*, *Repetir música atual* e *Repetir fila completa*.

---

## 7. Player de Karaokê e Segunda Tela / TV via HDMI

- Toque no mini-player ou no ícone de tela cheia para abrir o palco completo (suporte a orientação horizontal, play/pause, anterior, próxima, barra de progresso, controle de volume e painel lateral da fila).
- **Uso com TV / Projetor via HDMI**:
  1. Conecte seu tablet ou celular Android à TV usando um cabo/adaptador USB-C para HDMI (ou display externo compatível com `Presentation`).
  2. O aplicativo detecta a TV automaticamente e exibe o vídeo do karaokê (ou palco com letras `.lrc`), o número da música em destaque e o aviso **A SEGUIR** diretamente na TV.
  3. A tela do seu tablet/celular continua totalmente livre como console do operador para pesquisar músicas e gerenciar a fila sem interromper o vídeo na TV!
  4. Você pode ativar/desativar a saída HDMI no botão **HDMI** do player ou em **Configurações**.

---

## 8. Geração de Catálogo para Impressão (PDF, Excel e CSV)

1. Acesse a aba **Catálogo**.
2. Escolha o formato:
   - **PDF (A4 para impressão)**: pronto para imprimir em folhas A4, com número em destaque, cabeçalho personalizável, opção de **Índice Alfabético (A–Z)** e **Layout Econômico (2 colunas)** que comporta cerca de 90 músicas por folha A4, reduzindo o gasto de papel e tinta.
   - **Excel (.xlsx)**: planilha nativa com abas *Catálogo* e *Resumo por Ritmo*.
   - **CSV**: compatível com Excel em português (UTF-8 com BOM).
3. Escolha a ordenação (**Ordem numérica**, **Nome da música**, **Artista** ou **Separado por ritmos**) e se deseja o **Catálogo Completo** ou apenas um ritmo específico.
4. Clique em **GERAR CATÁLOGO** (para abrir/compartilhar diretamente do app) ou **Salvar em...** para escolher a pasta de destino.
5. Sempre que importar novas músicas, gere o catálogo novamente para mantê-lo atualizado com os novos números.

---

## 9. Backup, Restauração e Segurança

Na aba **Configurações**, você pode:
- **Fazer Backup Completo (JSON)** e **Restaurar**: salva todas as músicas, **preservando exatamente os números permanentes**, o contador da próxima numeração, todas as categorias personalizadas, configurações e (opcionalmente) a fila de espera atual.
- **Exportar / Importar Banco de Dados (.db)**: faz cópia integral do banco SQLite local.
- **Exportar / Importar Configurações**: salva ou restaura apenas preferências.
