## Tutor-Besprechung: 23.07.2025 13:05- 13:40

### 1. Kommunikation & Allgemeine Einschätzung

* Der Tutor äußerte sich **sehr zufrieden mit dem aktuellen Stand des Spiels**. 
* Er lobte insbesondere die **GUI** als "ganz ganz schön geworden" und befand das Spiel als "ganz gut spielbar", wobei er nur "kleinere Sachen" feststellen konnte.

### 2. Vom Tutor festgestellte Punkte und deren Status

Der Tutor gab spezifisches Feedback zu folgenden Bereichen:

*   **GUI / Visuelles**
    *   Weiße Balken im Vollbildmodus in der Lobby – **bereits gefixt**.
    *   Das "Reboot Feld" ist optisch etwas zu klein.
    *   Ein **Timer in der GUI** war manchmal sichtbar (unten rechts), manchmal nicht.
    *   Ein **Checkpoint-Zähler in der GUI** funktionierte nicht – dies ist **bekannt, aber noch nicht gefixt**.
    *   Für den **Laser Sound** wäre eine Art **Animation** (z.B. kurzes Aufleuchten in Bewegungsrichtung) wünschenswert, aber keine Pflicht.
    *   **Programmieren-UI**: Beim Auswählen von Karten schiebt sich das Feld nach oben und verkleinert die Map. Es wurde vorgeschlagen, die "Hand" auf die gleiche Ebene wie den Spielernamen und die Checkpoints zu legen, um mehr Platz für die Map zu schaffen und die Übersicht zu verbessern.

*   **Spiellogik / Bugs**
    *   Probleme beim Laden von Maps wurden festgestellt.
    *   **Conveyors (Förderbänder)**:
        *   Waren teilweise "glitschig" und rotierten in den Ecken nicht korrekt – **dies wurde bereits gefixt**.
        *   Blaue und grüne Conveyor Belts gingen manchmal 2-3 Schritte zu weit, insbesondere wenn sie das letzte Teil waren und den Roboter "hinausschleuderten".
        *   Die **Rotation des Roboters** auf den Conveyor-Feldern, wenn er aus einer bestimmten Richtung kommt und die Pfeile eine Drehung anzeigen, wurde festgestellt – **dies ist noch nicht gefixt**.
        *   Ein unsichtbarer Conveyor Belt auf der Karte "Death Trap" wurde bemerkt.
    *   **Reboot Point**: Die Richtung war nach dem Reboot automatisch immer "Nord" – **dies wurde bereits gefixt**.
    *   **Aktivierungsphase**: Teilweise wurde die Aktivierungsphase nur bei einem Client aktiviert. Board-Elemente wurden bei unterschiedlichen Clients an verschiedenen Orten angezeigt oder erst verzögert aktiviert, was zu Teleportationen führte. Dies könnte daran liegen, dass Conveyor PS aktiviert wurden, bevor alle Registerkarten durchgespielt waren.
    *   **Unsichtbarer Roboter**: Wenn ein Roboter einen anderen beim Rebooten wegschob, wurde der weggeschobene Roboter unsichtbar, bis die nächste Aktivierungsphase begann.
    *   **Pits (Gruben)**:
        *   Einige Gruben auf "Death Trap" waren nicht aktiv.
        *   Auf "Extra Crispy" wurden die Gruben anscheinend zu spät aktiviert, eventuell nur ein visuelles Problem.
    *   **KI-Funktionalität nach Spielende**: Die KI funktioniert nicht mehr, wenn das Spiel neu gestartet wird, und der **Testserver crasht**, wenn "AI is ready" zu nah an den "Player Values" gesendet wird – dieser **Bug auf dem Testserver wurde gefunden und intern weitergeleitet**.
    *   **Plötzliche Crashes**: Das Team hatte vorher Probleme mit plötzlichen Crashes. Diese konnten behoben werden, da es sich um Race Conditions beim Karten auswählen und Rebooten handelte, die mit dem Timer zusammenhingen.

### 3. Studentische Beiträge und Fehlerbehebungen

Die Teammitglieder gaben jeweils eine Zusammenfassung ihrer geleisteten Arbeit:

    *   Die **GUI wurde weiter umgebaut**, mit neuen Farben und Unterlegungen.
    *   **Neue Roboterbilder** wurden hinzugefügt, die alten Bilder mit Pfeilen wurden entfernt.
    *   Die Testserver-Anmeldung hinter dem Back-Button wurde entfernt; stattdessen beendet der Button das Spiel.
    *   Der **Ready Button leuchtet** jetzt.
    *   **Bugs in Karten behoben**: Die Spamkarte funktionierte nicht, und die Powerup-Karte reduzierte fälschlicherweise den Energy-Count.
    *   Die **Twister-Karte** wurde hinzugefügt, jedoch ohne die Bewegung der Checkpoints, da dies ein 2er-Protokoll ist.
    *   Allgemeines **Refactoring** erfolgte, inklusive Entfernen ungenutzter Methoden und Hinzufügen von Kommentaren.

    *   Die **Richtung des Reboot Point** wurde auf Serverseite implementiert.
    *   **Race Conditions** im Zusammenhang mit dem Timer und dem Reboot-Prozess wurden **erfolgreich behoben** und der Timer robuster gemacht.
    *   Die Funktion zum Senden der gespielten Registerkarten an den Discord Pile wurde implementiert.
    *   Allgemeines **Aufräumen des Codes** (z.B. unnötige `false`-Setzungen).

    *   **JavaDocs** wurden hinzugefügt, hauptsächlich für Netzwerk-Klassen (Client- und Server-Seite).
    *   Ein **Bug in der Spiellogik** wurde gefunden und behoben, bei dem mehrere Threads verwendet wurden. Es existierten zwei Spielwelten aufgrund einer doppelten Erstellung im Konstruktor des Spiels, was entfernt wurde. Eine Vermutung bestand, dass eventuell drei Spiele gleichzeitig liefen aufgrund des Timer-Threads, der zur Aktivierungsphase wechselte, anstatt das Batt zu stoppen.
    *   Ein **neues UML-Diagramm (Version 2)** wurde erstellt und im `Documents`-Ordner abgelegt, da die erste Version sehr unterschiedlich war.

    *   Der **Testserver-Bug** (Absturz beim Senden von "AI is ready" zu nah an "Player Values") wurde behoben.
    *   Der Fix für die **Richtung des Respawn Points** erfolgte in Zusammenarbeit mit Richard.
    *   Ein **Bug im Event Händler** wurde behoben, bei dem die `onChange`-Bedingung fälschlicherweise `Old Value == New Value` war.
    *   Diverse kleine Fixes und Verbesserungen wurden vorgenommen.
    *   Tests wurden auf **Ubuntu und macOS** durchgeführt. Es wurde erwähnt, dass JavaFX auf neueren Macs (M-Chips) möglicherweise separate JARs für verschiedene Prozessoren benötigt, was das Bündeln erschwert.

### 4. Nächste Schritte & Abgabe

*   **Abgabeordner**: Für die Abgabe sollen die JAR-Dateien sowie die gerenderten Java-Dokumentationen in einem eigenen Ordner enthalten sein.
*   **Präsentation**: Findet nächsten Dienstag um 11:00 Uhr statt. Studierende müssen ihren Studentenausweis und einen normalen Ausweis dabei haben. Es ist eine normale Prüfungssituation von etwa einer halben Stunde Dauer. Jeder stellt etwa 5 Minuten lang seine Beiträge zum Projekt vor. Es ist möglich, die IDE zu wechseln und spezifischen Code zu zeigen.
*   **Code-Inhalt**:
    *   **Prototypen-Karten** wie "Speed" oder "Trojan" sollen im Code **behalten werden**.
    *   **Ungenutzte JSON-Maps** können **entfernt werden**, da sie nicht mehr verwendet werden.

### 5. Weitere Diskussionen

*   **KI-Optionen**: Die Implementierung von **zwei KI-Optionen** (eine sucht auf einer Tiefe von drei Karten, die andere auf voller Tiefe) wird positiv für den Professor bewertet, auch wenn die eine ein "Wrapper" für die andere ist.
*   **Sound**:
    *   JavaFX liefert das Media-Modul nicht immer für alle Betriebssysteme mit; Sound wird nur abgespielt, wenn das Modul verfügbar ist.
    *   Eine MP3-Datei (ca. 4 Minuten lang) ist im Spiel enthalten und wird in der Lobby abgespielt. Es muss noch getestet werden, ob sie bei einer längeren Vorstellung (20 Minuten im Spiel) durchgängig loopt.
    *   Ein Mute-Button existiert bereits, verursacht jedoch Probleme mit dem "Sceneviewer" in JavaFX. Alternativ kann der Sound über das Betriebssystem stummgeschaltet werden.
    *   Für die KI ist kein separater Sound vorgesehen.