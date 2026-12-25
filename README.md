# Wekker-app

Een Android-wekker die pas stopt als je een minigame hebt gehaald.

> **Status:** het ontwerp is klaar, de app wordt nu gebouwd. Er is nog geen versie om te installeren. De naam is tijdelijk.

<p>
  <img src="docs/wekker-gaat.png" width="24%" alt="De wekker gaat om 07:00, met de knoppen Uitzetten en Snooze">
  <img src="docs/skill-check.png" width="24%" alt="De game Skill check: stop de naald in de zone">
  <img src="docs/mijn-wekkers.png" width="24%" alt="De lijst met wekkers">
  <img src="docs/wekker-instellen.png" width="24%" alt="Een wekker instellen: tijd, dagen en snoozetijd">
</p>

*Schermen uit het ontwerp.*

## Waarom

Een gewone wekker druk je half slapend uit, en daarna slaap je verder. Bij deze wekker moet je eerst kijken, nadenken en reageren. Dat lukt niet op de automatische piloot.

De app is voor iedereen die vroeg op moet en moeite heeft met wakker worden. Hij is een wekker, geen behandeling voor slaapproblemen.

## Hoe het werkt

1. De wekker gaat en je telefoon trilt.
2. Je kiest **Uitzetten** of **Snooze**.
3. Je speelt één willekeurige minigame.
4. Gehaald? Dan is de wekker uit, of stil voor de snoozetijd die je zelf kiest. Niet gehaald? Dan probeer je het opnieuw.
5. Een paar minuten later vraagt de app of je nog wakker bent. Antwoord je niet, dan gaat de wekker opnieuw.

Snoozen kan maximaal 2 keer. Loopt er iets vast, dan zet de noodknop de wekker altijd uit: 30 seconden vasthouden.

## De minigames

| Skill check | Vliegen | Spot de fout | Volgorde |
|:---:|:---:|:---:|:---:|
| <img src="docs/skill-check.png" width="180" alt="Skill check"> | <img src="docs/vliegen.png" width="180" alt="Vliegen"> | <img src="docs/spot-de-fout.png" width="180" alt="Spot de fout"> | <img src="docs/volgorde.png" width="180" alt="Volgorde"> |
| Stop de naald 4 keer in de zone | Vlieg door 3 poorten achter elkaar | Tik in 2 zinnen op de typfout | Tik 1-A-2-B tot en met 5-E |

Je krijgt nooit twee keer achter elkaar dezelfde game. Tijdens het spelen wordt de lucht lichter, tot de zon op is.

## Instellingen

<img src="docs/instellingen.png" width="220" align="right" alt="Het scherm Instellingen">

- Standaardgeluiden of je eigen muziek
- Geluid dat rustig opbouwt
- Trillen aan of uit
- Games in het Nederlands, Engels of Russisch
- De vraag of je nog wakker bent, na 3, 5 of 10 minuten
- Een voorbeeld, zodat je vooraf ziet en hoort hoe de wekker gaat

De app werkt straks zonder internet en zonder account.

<br clear="right">

## Techniek

Kotlin en Jetpack Compose, voor Android 12 en hoger.

## Planning

Alles wat nog gebouwd moet worden, staat in de [issues](../../issues), verdeeld over vijf [mijlpalen](../../milestones).
