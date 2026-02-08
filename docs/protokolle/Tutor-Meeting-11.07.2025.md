# Tutor-Meeting

## Allgemeine Informationen
*   Tests wurden hochgeladen.
*   Die **Deadline für die Abgabe des spielbaren Spiels ist Ende des Monats**.
*   Es werden **keine neuen Aufgaben oder Features** mehr hinzugefügt.
*   Das optionale Protokoll 2.0 ist derzeit wahrscheinlich nicht notwendig, es sei denn, der große Absturz-Bug ist schnell behoben und es gibt freie Kapazitäten.
*   Die Kommunikation wird weiterhin über Discord erfolgen.

## Fortschrittsbericht der Gruppenmitglieder

### Richard
*   Hat Bots debuggt, um deren Funktion auf neuen Maps zu prüfen.
*   Hat festgestellt, dass die Unterstützung für **mehrere Checkpoints** noch hinzugefügt und gepusht werden muss.
*   Muss noch implementieren, dass Roboter auf verschiedenen Maps in die Richtung der Antenne schauen; dies sollte schnell umgesetzt sein.
*   **Hauptproblem: Das Spiel hört manchmal auf zu funktionieren oder stürzt ab**. Die genaue Ursache ist noch unbekannt.
*   Hat Kommentare in seinem Teil des Codes hinzugefügt.

### Amelie (Bezug zu GUI)
*   Hat weiter an der **grafischen Oberfläche (GUI)** gearbeitet.
*   Hat aufgrund eines Aufenthalts in Österreich noch nicht alle Änderungen gepusht, plant dies aber bald zu tun.
*   **Hat die gesamte Anwendung größenverstellbar gemacht, sodass sie in jeder Ansicht funktioniert**. Jedes Fenster soll größenverstellbar sein und korrekt angezeigt werden.
*   Hat insbesondere die Fenstergrößen angepasst.
*   Hat das Design der **Roboterauswahl** überarbeitet, da sie im Vollbildmodus verschoben war und designtechnisch nicht passend erschien.

### Daniel
*   War letzte Woche krank und konnte keine Beiträge leisten.
*   Wurde erst kürzlich aus dem Krankenhaus entlassen.
*   Hatte diese Woche keine Commits.
*   Seine Hauptaufgabe (Karten) war bereits weitgehend abgeschlossen.
*   Sollte ursprünglich bei anderen Aufgaben unterstützen.
*   **Bietet an, nächste Woche bei der Behebung des Absturzproblems des Spiels zu helfen**, da es wie eine wichtige Baustelle klingt.

### Kai (Bezug zu Netzwerk & KI-Spieler)
*   Hat die **Lobby-Logik auf der Serverseite** erweitert, um das Spielen mit KI zu ermöglichen.
*   Hat alle Maps hardcodiert.
*   Hat zu Wochenbeginn Bugfixing durchgeführt.
*   **Hat einen möglichen Fall für das Abstürzen des Spiels gefunden**: Wenn die KI sehr langsam gemacht wird, hängt sich der Server nicht auf; konnte dies aber nicht weiter untersuchen.
*   **Hat hauptsächlich an der KI gearbeitet, um sie intelligent zu machen, und verwendet dafür einen Greedy-Algorithmus (nicht mehr nur zufällige Züge)**.
*   Die KI sollte gut funktionieren, ist aber aufgrund des übergeordneten Spielabsturzproblems noch nicht als "bug-free" bestätigt.
*   Plant, die KI spätestens morgen vollständig fertigzustellen.

## Meilenstein-Status

### Meilenstein 4: Spielbare Version
*   Das übergeordnete Ziel ist ein **funktionierendes Spiel trotz möglicher Bugs**.
*   Die **Integration von Protokoll und GUI** ist erforderlich. Amelie arbeitet intensiv an der GUI, und Kai's Arbeit an der Lobby-Logik trägt zur Protokollanbindung bei.
*   **Map-Wechsel, Kartenauswahl und rundenbasierte Bewegung** müssen umsetzbar sein. Richard's Debugging auf neuen Maps und seine Feststellungen zu Checkpoints und Roboter-Ausrichtung sind hierfür relevant.
*   Die GUI-Ansicht muss **frei gestaltbar** sein. Amelie's Anpassungen zur Größenverstellbarkeit sind ein direkter Beitrag dazu.
*   Ein **großer Bug, der das Spiel zum Absturz bringt**, ist das aktuell größte Hindernis und muss behoben werden. Daniel hat seine Hilfe bei der Behebung dieses Problems angeboten.
*   **Die Deadline für diesen Meilenstein ist Ende des Monats**.

### Meilenstein 5: KI-Spieler
*   Der ursprünglich definierte erste Schritt, der zufällige Züge und Protokollanbindung umfasste, wurde durch Kai's Arbeit an einer **intelligenten KI mit einem Greedy-Algorithmus bereits übertroffen**.
*   Die KI ist demnach weit fortgeschritten und sollte gut funktionieren, ihre volle Bugfreiheit kann jedoch aufgrund des übergeordneten Absturz-Bugs des Spiels noch nicht garantiert werden.

---
Ende des Meeting