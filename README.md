<p align="center"><img src="fotos/logo.jpg" width="260" alt="Logo do Quinze Coroas"></p>

# Quinze Coroas

RPG medieval em português para Minecraft Java 1.20.1 com Forge. São 15 reinos, cada um com capital, leis, preços e costumes próprios, e o jogador tem 3 vidas.

[Site](https://quinze-coroas.pages.dev) · [Discord](https://discord.gg/Am8njMuHhq) · [YouTube](https://www.youtube.com/@Sayons-io)

![Castela, a capital do meio do mapa](fotos/castela.jpg)

> **O jogo completo não está aqui.** Este repositório tem fotos e quatro arquivos do código, para mostrar o trabalho. O modpack e o servidor são para quem tem o acesso, vendido no [site](https://quinze-coroas.pages.dev).

## Situação

| | |
|---|---|
| Modpack | 97% pronto: 326 de 334 itens da lista (contagem de 30/12/2026) |
| Primeiro teste | previsto para 08/01/2027 |
| Versão completa | prevista para 15/01/2027 |
| Falta | montar o servidor, testar com mais gente jogando junto e publicar a versão para baixar |

## O que vai ter

- **Reinos:** rei, conselho, eleição, impostos, cidadania, alianças e guerras. O jogador também pode fundar o próprio reino.
- **Moradores:** têm casa, família e emprego. Trabalham, voltam para casa e dormem.
- **Lojas:** estoque e preço mudam de um reino para o outro, e dá para pechinchar.
- **Sobrevivência:** fome, sede, sono, frio, calor e ferimentos. O hospital cobra pela consulta.
- **Crime e justiça:** guardas, multa, cadeia e julgamento com testemunhas.
- **Viagens:** a cavalo, de caravana ou de navio, em um mundo com mais de 30 mil blocos de ponta a ponta.
- **Três vidas:** na terceira morte o jogador perde casa, dinheiro, itens e nível.

Item, dinheiro e nível do jogo não são vendidos.

## Fotos

| | |
|---|---|
| ![Castela à noite](fotos/castela-noite.jpg) Castela à noite | ![Noruega](fotos/noruega.jpg) Noruega |
| ![Navarra](fotos/navarra.jpg) Navarra | ![Havaí](fotos/havai.jpg) Havaí |
| ![Mali](fotos/mali.jpg) Mali | ![Rua com moradores](fotos/moradores.jpg) Moradores na rua |
| ![Hospital Real](fotos/hospital.jpg) Hospital Real, em Castela | ![Navio](fotos/navio.jpg) Navio em viagem |

![Tela da construtora](fotos/construtora.jpg)

Tela da construtora, onde o jogador escolhe a casa e contrata a obra.

## Trechos do código

O mod é escrito em Java 17. Estes arquivos são só para leitura: dependem do resto do mod e não compilam sozinhos.

| Arquivo | O que faz |
|---|---|
| [Dia.java](codigo/Dia.java) | A rotina dos moradores: a que horas cada tipo de pessoa trabalha, come e dorme. |
| [Passos.java](codigo/Passos.java) | Como o morador anda pela cidade, abre e fecha portas e se solta quando fica preso. |
| [Boatos.java](codigo/Boatos.java) | As fofocas: partem de um fato do servidor, viajam entre as cidades e mudam no caminho. |
| [Paladar.java](codigo/Paladar.java) | Quem come sempre o mesmo prato enjoa. Quem varia fica satisfeito por mais tempo. |

A equipe está no [site](https://quinze-coroas.pages.dev). Usamos IA como ferramenta no desenvolvimento.

## Direitos

© 2026 Equipe Quinze Coroas. Todos os direitos reservados. Não é código aberto: copiar, modificar ou usar qualquer parte em outro projeto exige autorização por escrito. Leia a [licença](LICENSE).

NÃO É UM PRODUTO OFICIAL DO MINECRAFT. NÃO É APROVADO NEM ASSOCIADO À MOJANG OU À MICROSOFT.
