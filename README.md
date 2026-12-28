# DriveHub — Multimídia + OBD2 + WhatsApp

App Android completo de multimídia para carro.

## Funcionalidades

- **OBD2 Bluetooth** (ELM327) com 14 sensores ao vivo
- **Dashboard** com gauges de velocidade e RPM + cards de dados
- **Player de música real** (lê as músicas do celular com ExoPlayer)
- **WhatsApp** (notificações + leitura em voz alta + resposta por voz)
- **Diagnósticos** (ler e limpar códigos de falha)
- **Google Maps** com localização atual
- Interface em modo paisagem otimizada para carro

## Como abrir

1. Extraia o `DriveHub.zip`
2. Abra a pasta no **Android Studio**
3. Aguarde o Gradle sincronizar
4. Rode no celular (recomendado) ou emulador

## Configurações após instalar

### WhatsApp (obrigatório)
1. Configurações do Android → Apps → Acesso especial → Acesso a notificações
2. Ative o **DriveHub**

### OBD2
1. Pareie o adaptador ELM327 no Bluetooth do celular
2. No app clique em **Conectar** e selecione o adaptador

### Google Maps
1. Crie uma chave de API no Google Cloud Console (Maps SDK for Android)
2. Substitua `SUA_CHAVE_DO_GOOGLE_MAPS_AQUI` no `AndroidManifest.xml`

### Músicas
O app pede permissão de acesso às músicas automaticamente.

## Sensores OBD2 suportados

- Velocidade, RPM
- Temperatura do motor e do ar de admissão
- Carga do motor, posição do acelerador
- Voltagem da bateria, nível de combustível
- MAF (fluxo de massa de ar), MAP (pressão do coletor)
- Avanço de ignição, Short Fuel Trim
- Temperatura ambiente, tempo ligado

## Requisitos

- Android 8.0+ (API 26)
- Adaptador OBD2 Bluetooth ELM327
- Permissão de notificações para WhatsApp
