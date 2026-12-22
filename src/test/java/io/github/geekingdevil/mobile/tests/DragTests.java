package io.github.geekingdevil.mobile.tests;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.geekingdevil.mobile.screens.DragScreen;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

@Epic("Native demo app")
@Feature("Gestures")
public class DragTests extends BaseTest {

    @Test(groups = {"regression", "gestures"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Dragging every piece onto its zone solves the puzzle")
    public void solvingThePuzzleShowsSuccess() {
        DragScreen drag = tabBar.openDrag().solve();
        assertThat(drag.isSolved()).as("success message shown").isTrue();
        drag.retry();
        assertThat(drag.hasPieceToPlace("l1")).as("puzzle reset").isTrue();
    }

    @Test(groups = {"smoke", "gestures"})
    @Severity(SeverityLevel.NORMAL)
    @Story("A single piece can be placed")
    public void singlePieceCanBePlaced() {
        DragScreen drag = tabBar.openDrag().placePiece("c2");
        assertThat(drag.hasPieceToPlace("c2")).as("piece c2 consumed by its drop zone").isFalse();
        assertThat(drag.hasPieceToPlace("l1")).as("other pieces remain").isTrue();
    }
}
