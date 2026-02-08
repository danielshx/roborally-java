# UIFramework

This framework provides a simple structure for managing JavaFX user interfaces. It is designed to handle different views and their coordination.

## Core Components

### `CommonApplicationCoordinator`
The `CommonApplicationCoordinator` is the central piece of the framework. It manages the lifecycle of different UI components. Its main responsibilities are:
-   Displaying UI components (`CommonUI`).
-   Caching scenes and controllers to improve performance by reusing them.
-   Managing the primary JavaFX `Stage`.

To show a view, you can use the `showCommonUI` method:
```java
coordinator.showCommonUI(MyCustomUI.class);
```

### `CommonUI`
`CommonUI` is an interface that all UI components must implement. It defines the contract for a UI view within the framework.
-   `setCoordinator(T coordinator)`: Sets the coordinator for the UI component, allowing it to interact with other parts of the application.
-   `getResourcePath()`: Returns the path to the FXML file that defines the UI layout.

Example of a simple `CommonUI` implementation:
```java
public class MyCustomUI implements CommonUI {
    private CommonApplicationCoordinator coordinator;

    @Override
    public <T extends CommonApplicationCoordinator> void setCoordinator(T coordinator) {
        this.coordinator = coordinator;
    }

    @Override
    public String getResourcePath() {
        return "/path/to/your/view.fxml";
    }
}
```

### `CommonLayout`
`CommonLayout` is an abstract class for creating composite UIs. It allows you to combine multiple `CommonUI` components into a single layout.
-   `getUiElements()`: This abstract method must be implemented to provide a list of `CommonUI` classes that are part of this layout.
-   It initializes all child UI elements and sets their coordinator.

Example of a `CommonLayout`:

```java
import javafx.fxml.FXML;
import javafx.scene.layout.AnchorPane;

public class MyCustomLayout extends CommonLayout {
    @FXML
    private AnchorPane headerContainer;
    
    @FXML
    private AnchorPane bodyContainer;
    
    @FXML
    private AnchorPane footerContainer;


    @Override
    public List<Class<? extends CommonUI>> getUiElements() {
        return List.of(HeaderUI.class, BodyUI.class, FooterUI.class);
    }

    @Override
    public <T extends CommonApplicationCoordinator> void setCoordinator(T coordinator) {
        super.setCoordinator(coordinator);
        
        // Embed all UI elements in the layout
        // All UI elements already have their coordinator set
        for (Class<? extends CommonUI> uiClass : getUiElements()) {
            var view = uiClass.view();
            switch (uiClass) {
                case HeaderUI h -> {
                    headerContainer.getChildren().clear();
                    headerContainer.getChildren().add(view);
                }
                case BodyUI b -> {
                    bodyContainer.getChildren().clear();
                    bodyContainer.getChildren().add(view);
                }
                case FooterUI f -> {
                    footerContainer.getChildren().clear();
                    footerContainer.getChildren().add(view);
                }
                default -> {
                }
            }
        }
    }

    @Override
    public String getResourcePath() {
        return "/path/to/your/layout.fxml";
    }
}
```

## How to Use

1.  **Create your FXML files** for your views.
2.  **Create a corresponding class** for each view that implements `CommonUI`.
3.  **Implement the `getResourcePath` method** to point to the FXML file.
4.  If you have a main application coordinator, it should extend `CommonApplicationCoordinator`.
5.  **Use the `showCommonUI` method** from your coordinator to display your views.

