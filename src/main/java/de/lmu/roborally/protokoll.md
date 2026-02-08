Übersicht
• (Neu) Support für folgende Spielfelder: Extra Crispy, Lost Bearings, Death Trap
• (Neu) Fehlerbehandlung von Verbindungsverlust
• (Neu) Support für Schadenskarten
• (Offen) Kein Support für Upgradekarten
1 Grundlagen
Die Daten werden über TCP als JSON-Objekte übertragen. Als Zeichensatz wird hierfür UTF-8
verwendet, wobei unterschiedliche Nachrichtentypen durch sogenannte Wrapper-Objekte mo-
delliert sind.
Ein Objekt darf dabei stets nur eine Nachricht enthalten und sieht folgendermaßen aus:
{
"messageType": "Sample",
"messageBody": {
"keyOne": "valueOne",
"keyTwo": "keyTwo"
}
}
Statt eines primitiven "value" können hier jedoch auch komplexere JSON-Objekte auftreten. So
kann ein "messageBody" z.B. mehrere Objekte und / oder Listen enthalten. Auch Kombinatio-
nen aus primitiven Typen und Objekten sind denkbar.
In guter Informatiker-Manier beginnen wir beim Zählen von Folgen mit 0, d. h. die Register oder
Spielfiguren werden beispielsweise mit 0 nummeriert.
1
2 Verbindungsaufbau
Verbindung erfolgreich
Nach dem Aufbau der TCP-Verbindung sendet der Server seine Protokollversion an den Client.
{
"messageType": "HelloClient",
"messageBody": {
"protocol": "Version 1.0"
}
}
Verbindungsverlust
Es kann jederzeit vorkommen, dass ein Client die Verbindung verliert.
Um dies regelmäßig zu kontrollieren, sendet der Server folgende Nachricht regelmäßig alle 5
Sekunden. Diese Nachricht wird mit derselben Nachricht vom Client quittiert.
{
"messageType": "Alive",
"messageBody": {}
}
Gruppenidentifikation
Anschließend antwortet der Client mit Informationen zu seiner benutzten Protokollversion, dem
Gruppennamen und ob es sich um den Login einer KI handelt.
Die Client ID ist hier optional zu senden. Näheres dazu im Abschnitt "Verbindungsverlust".
{
"messageType": "HelloServer",
"messageBody": {
"group": "TolleTrolle",
"isAI": false,
"protocol": "Version 1.0",
"clientID": 42
}
}
Sollte der Server die Protokollversion der Gruppe nicht unterstützen, so ist die Verbindung ab-
zubrechen. Genaueres hierzu im Teil: Besondere Nachrichten
Übergabe der Client ID
Ist alles in Ordnung, erhält der Client vom Server eine Nummer zugewiesen.
Diese sollte im positiven Bereich liegen und muss natürlich einzigartig sein.
2
{
"messageType": "Welcome",
"messageBody": {
"clientID": 42
}
}
3 Lobby
Setzen des Spielernamens und der Figur
Nach dem erfolgreichen Verbindungsaufbau kann ein Spieler seinen Namen und seine Spiel-
figur auswählen (das Zählen der Spielfiguren wird bei 0 begonnen). Die Spielfigur soll dabei
einzigartig sein, der Spielername darf mehrfach vergeben werden.
{
"messageType": "PlayerValues",
"messageBody": {
"name": "Nr. 5",
"figure": 5
}
}
Bestätigung der Spielerauswahl
Eine bereits vergebene Figur soll, wie im Bereich Besondere Nachrichten beschrieben, quittiert
werden. Valide Wünsche werden für alle verbundenen Clients sichtbar bestätigt.
{
"messageType": "PlayerAdded",
"messageBody": {
"clientID": 42,
"name": "Nr. 5",
"figure": 5
}
}
Bedenken Sie, dass neu hinzukommende Clients auch nachträglich über bereits vorhandene
Spieler informiert werden müssen.
Bereitschaft signalisieren
Sobald ein Spieler seine Auswahl erfolgreich getroffen hat, kann er dem Server signalisieren
bereit zu sein. Diese Meinung kann er via Boolean aber auch zurückziehen!
3
{
"messageType": "SetStatus",
"messageBody": {
"ready": true
}
}
Bereitschaft bestätigen oder widerrufen
Von Seiten des Servers wird der Spielerstatus an alle verbundenen Clients verteilt.
{
"messageType": "PlayerStatus",
"messageBody": {
"clientID": 42,
"ready": true
}
}
Auch diesen Status müssen neu verbindende Clients empfangen.
Map auswählen
Der erste Spieler, der Bereitschaft signalisiert, darf die Map auswählen, auf der gespielt wird.
Falls der erste Spieler die Bereitschaft widerruft oder das Spiel verlässt, ist der nächste Spieler
an der Reihe. Falls es nur KIs gibt, wählt der Server eine zufällige Map. Damit ein sofortiger
Spielstart bei zwei KIs vermieden wird, soll der Parameter "MinPlayer" beim Serverstart als
Flag übergeben werden können. Um eine Map auszuwählen, wird folgende Nachricht vom Ser-
ver verschickt:
{
"messageType": "SelectMap",
"messageBody": {
"availableMaps": ["Dizzy Highway"]
}
}
Daraufhin antwortet der Spieler mit folgender Nachricht (Beispiel):
{
"messageType": "MapSelected",
"messageBody": {
"map": "Dizzy Highway"
}
}
4
Diese Nachricht wird vom Server auch an alle Spieler weitergeleitet, um die Auswahl des Start-
boards zu erleichtern.
Sind alle Spieler bereit (mind. 2!), erstellt der Server die Karte und teilt diese den anderen mit.
Jedes Feldobjekt beinhaltet die einzelnen Feldtypen und deren Orientierung.
• Die Map wird als JSON-Dateien gespeichert und mit einem Parser weiterverarbeitet.
• Die Map wird als ListX ListY ListField FieldTyp übertragen und ist wie ein Koordi-
natensystem aufgebaut. x0,y0 ist links oben. x5,y0 liegt rechts vom ersten Feld.
• Felder können mehr als einen Typus haben. Daher die dritte verschachtelte Liste, um
Felder wie "eine Wand mit Laser" zu modellieren.
• Leere Felder (z.B. bei nicht rechteckigen Spielfeldern) werden mit null belegt.
• Valide Feldtypen sind: Empty, StartPoint, ConveyorBelt, PushPanel, Gear, Pit, Energy-
Space, Wall, Laser, Antenna, CheckPoint, RestartPoint
• Als Grundlage für die Orientierung dient die Aktion der Felder: Bei einem ConveyorBelt
die Zufluss- bzw. Abflussrichtung, bei einem Push-Panel die Pushrichtung, usw. Felder,
die keine Effekte haben (z.B. Checkpoints) bekommen kein Attribut "orientations".
• "ConveyorBelt" hat mindestens zwei Orientierungen. Die erste gibt die "Abflussrichtung"
an, in die ein Bot geschoben wird, alle folgenden geben die "Zuflussrichtung" an. Damit
können sowohl normale als auch rotierende Conveyor Belts umgesetzt werden. Es gibt
folgende Orientierungen: "top", "bottom", "right", "left". Das Feld hat einen zusätzlichen
Wert für Speed (1 / 2 - Grün / Blau).
• Die Orientierung von "Gear" ist als Drehrichtung zu interpretieren. Hierbei ist sie z.B.
im Uhrzeigersinn als "clockwise" und gegen den Uhrzeigersinn als "counterclockwise"
anzugeben.
• Die "Antenna" Orientierung gibt die Senderichtung an.
• "EnergySpaces", "Laser" und "CheckPoint" haben einen zusätzlichen Wert "count" für die
vorhandene Energie und die Anzahl der Laser bzw. Nummer des Punktes.
• "PushPanel" inkludiert eine Liste der Register, in denen sie aktiv werden.
• "Wall" kann mehrere Orientierungen haben. Diese geben die Seiten an, die mit einer Wand
geblockt werden.
• Jedes Feld hat einen Wert "isOnBoard", der angibt, auf welchem Feld es liegt (Unterschied
beim Reboot). Die Boardbezeichnungen können Sie dem Regelwerk entnehmen.
5
Beispiel für eine Map mit komplexen Feldern
x0;y0: Blauer Belt, dessen Abflussrichtung oben ist und der rechts und unten eine Zuflussrich-
tung hat.
x0;y1: Panel, das nach links schiebt, wenn Register zwei oder vier aktiv sind.
x1;y0: Wall, die oben und rechts begrenzt und einen Doppel-Laser nach unten verschießt.
x1;y1: Leeres Feld
Jedes der beschriebenen Felder liegt nicht auf dem Startboard.
{
"messageType": "GameStarted",
"messageBody": {
"energy": 5,
"gameMap": [
[
[
{
"type": "Empty",
"isOnBoard": "1B",
},
{
"type": "ConveyorBelt",
"isOnBoard": "1B",
"speed": 2,
"orientations": [
"top",
"right",
"bottom"
]
}
],
[
{
"type": "Empty",
"isOnBoard": "1B",
},
{
"type": "PushPanel",
"isOnBoard": "1B",
"orientations": [
"left"
],
"registers": [
2, 4
]
}
]
],
[
[
{
"type": "Empty",
"isOnBoard": "4A",
},
{
"type": "Wall",
"isOnBoard": "4A",
"orientations": [
"top",
6
"right"
]
},
{
"type": "Laser",
"isOnBoard": "4A",
"orientations": [
"bottom"
],
"count": 2
}
],
[
null
]
]
]
}
}
4 Chatnachrichten
Privat senden
Spieler sollen untereinander Nachrichten austauschen können. Diese werden vom Server verteilt.
Ein Client kann eine private Nachricht an Client ID 42 wie folgt veranlassen:
{
"messageType": "SendChat",
"messageBody": {
"message": "Yoh, Bob! How is your head doing after last night?",
"to": 42
}
}
Privat verteilen
Der Server steht in der Pflicht, diese Nachricht nur dem richtigen Spieler zu schicken.
{
"messageType": "ReceivedChat",
"messageBody": {
"message": "Yoh, Bob! How is your head doing after last night?",
"from": 42,
"isPrivate": true
}
}
Öffentlich senden
Im Falle einer Nachricht für alle Spieler wird "to" zu -1.
7
{
"messageType": "SendChat",
"messageBody": {
"message": "Hi all! I will crush your robots in no time.",
"to": -1
}
}
Öffentlich verteilen
Hier kann die Nachricht normal im Chatfenster ausgegeben werden.
{
"messageType": "ReceivedChat",
"messageBody": {
"message": "Hi all! I will crush your robots in no time.",
"from": 42,
"isPrivate": false
}
}
5 Besondere Nachrichten
Fehlerhafte Nachrichten
Bei einer fehlerhaften Nachricht des Clients soll der Server den Client entsprechend informieren.
Der Client soll den Fehler registrieren und die Fehlernachricht ausgeben. Dies geschieht optional
mit einer detaillierten Beschreibung oder nur mit einem generellen Hinweis. Die Fehlernachricht
dient nur zur Information des Benutzers und soll im Code nicht zur Korrektur genutzt werden.
{
"messageType": "Error",
"messageBody": {
"error": "Whoops. That did not work. Try to adjust something."
}
}
Wenn ein Verbindungsverlust auftritt, soll das den anderen natürlich mitgeteilt werden. Wie Sie
mit dieser Situation dann umgehen, ist Ihnen überlassen. Auch eine erneute Verbindung kann
gestattet werden. Natürlich macht dies nur Sinn, wenn der Roboter vorher nicht entfernt wurde.
{
"messageType": "ConnectionUpdate",
"messageBody": {
"clientID": 9001,
"isConnected": false,
"action": "AIControl"
8
}
}
Mögliche Optionen sind also
• Remove: Entfernt den Roboter des Clients aus dem Spiel.
• AIControl: Eine KI übernimmt die Kontrolle.
• Ignore: Der Client wird ignoriert, verbleibt aber (regungslos) im Spiel. Sein Roboter kann
weiterhin Interaktionen auslösen, wird aber nicht mehr aktiv bewegt.
• Reconnect: Der Client ist wieder online und verbunden. Dafür sollen die Nachrichten aus
dem Abschnitt "Verbindungsaufbau" mit einer zusätzlichen Client ID verwendet werden.
Es ist nicht nötig, jede dieser Optionen umzusetzen. Es ist ausreichend, die "Remove" Version
zu implementieren.
6 Spielkarten
Karten spielen
Basiskarten werden ganz rudimentär als String übertragen. Natürlich sollten diese Karten in
Ihrem Modell trotzdem in Objektform hinterlegt sein!
{
"messageType": "PlayCard",
"messageBody": {
"card": "MoveI"
}
}
Der Server gibt dies an die anderen Clients weiter.
{
"messageType": "CardPlayed",
"messageBody": {
"clientID": 2,
"card": "MoveI"
}
}
Programmierkarten
MoveI, MoveII, MoveIII, TurnLeft, TurnRight, UTurn, BackUp, PowerUp und Again.
Schadenskarten
Spam, Worm, Virus und Trojan.
9
Achtung: Die Beschreibung des Viruskarteneffekts im Regelwerk weicht vom Kartentext ab (s.
Regeln S. 15). Wir gehen folgendermaßen vor: Jeder Roboter innerhalb des 6-Feld-Radius be-
kommt eine SPAM Karte.
Besondere Programmierkarten
EnergyRoutine, SandboxRoutine, WeaselRoutine, SpeedRoutine, SpamFolder und RepeatRou-
tine.
Upgradekarten sind in dieser Version des Protokolls noch nicht inkludiert.
7 Spielzug abhandeln
Aktiven Spieler setzen
Der Server gibt eine kurze Nachricht aus, um den aktuell aktiven Spieler zu bestimmen. Entge-
gen der offiziellen Anleitung beginnt derjenige, der zuerst die Verbindung aufgebaut hat.
{
"messageType": "CurrentPlayer",
"messageBody": {
"clientID": 7
}
}
(Druck-)fehler in der englischen Spieleanleitung (S. 4, Reihenfolge der Roboter):
• Falsch: Zoom Bot (grün), Smash Bot (gelb), Hulk x90 (rot)
• Richtig: Smash Bot (gelb), Zoom Bot (grün), Hulk x90 (rot)
Aktive Spielphase setzen
Die aktuelle Phase wird mittels einer eigenen ID übertragen. Hierbei gilt:
0 => Aufbauphase, 1 => Upgradephase, 2 => Programmierphase, 3 => Aktivierungsphase
{
"messageType": "ActivePhase",
"messageBody": {
"phase": 3
}
}
7.1 Aufbauphase
Startpunkt wählen
Spieler setzen ihren Startpunkt wie folgt:
10
