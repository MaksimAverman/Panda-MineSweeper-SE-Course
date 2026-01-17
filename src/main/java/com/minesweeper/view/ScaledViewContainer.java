package com.minesweeper.view;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.transform.Scale;

/**
 * Shared scaling container for non-game screens.
 * Keeps a fixed base size and scales/centers content to fit the window.
 */
public class ScaledViewContainer extends StackPane {

    public static final double BASE_WIDTH = 1600;
    public static final double BASE_HEIGHT = 1000;

    private final Group scaledRoot;
    private final Scale scaleTransform;

    public ScaledViewContainer(Node content) {
        scaledRoot = new Group(content);
        scaleTransform = new Scale(1.0, 1.0, 0, 0);
        scaledRoot.getTransforms().add(scaleTransform);
        scaledRoot.setManaged(false);

        getChildren().add(scaledRoot);
        StackPane.setAlignment(scaledRoot, Pos.CENTER);
        setMinSize(0, 0);
        setPrefSize(BASE_WIDTH, BASE_HEIGHT);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        layoutBoundsProperty().addListener((o, ov, nv) ->
            updateScale(nv.getWidth(), nv.getHeight()));
        updateScale(getLayoutBounds().getWidth(), getLayoutBounds().getHeight());
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        updateScale(getWidth(), getHeight());
    }

    private void updateScale(double availableWidth, double availableHeight) {
        if (availableWidth <= 0 || availableHeight <= 0) {
            return;
        }
        double scale = Math.min(availableWidth / BASE_WIDTH, availableHeight / BASE_HEIGHT);
        scaleTransform.setX(scale);
        scaleTransform.setY(scale);

        double scaledWidth = BASE_WIDTH * scale;
        double scaledHeight = BASE_HEIGHT * scale;
        scaledRoot.setTranslateX((availableWidth - scaledWidth) / 2.0);
        scaledRoot.setTranslateY((availableHeight - scaledHeight) / 2.0);
    }
}
