package ph.com.guanzongroup.cas.param.ui;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ph.com.guanzongroup.appdriver.agent.ShowDialogFX;
import ph.com.guanzongroup.appdriver.agent.ShowMessageFX;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenAccess;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenInterface;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.appdriver.constant.Logical;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.controller.ParamRecord;
import ph.com.guanzongroup.cas.param.form.FieldType;
import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamAction;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.form.RelatedList;
import ph.com.guanzongroup.cas.param.services.ParamControllers;

/**
 * The shared maintenance screen of every parameter (ParamScreen.fxml): the
 * fields come from the parameter's form, so one screen replaces the
 * near-identical integsys parameter screens.
 *
 * <p>
 * New, Browse (or Enter / F3 in Find), Update, Save, Cancel, Activate /
 * Deactivate, the parameter's own buttons (Confirm, Void, ...), History and
 * Close. Lookup fields search with Enter or F3. Shortcuts: Ctrl+N, Ctrl+O,
 * Ctrl+E, Ctrl+S, Esc (cancel while editing). User access actions: NEW,
 * UPDATE, ACTIVATE and the keys of the parameter's buttons.</p>
 *
 * <p>
 * A parameter's screen is a two-line subclass naming its controller (see
 * BrandScreen).</p>
 */
public abstract class ParamScreen implements Initializable, ScreenInterface {

    private static final Logger LOG = Logger.getLogger(ParamScreen.class.getName());
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");
    private static final DecimalFormat WHOLE = new DecimalFormat("#,##0");

    private GRiderCAS poApp;
    private ParamRecord poRecord;
    private ParamForm poForm;
    private Runnable poOnClose;
    private boolean pbShowing;
    private final Map<String, Control> paFields = new LinkedHashMap<>();
    private final Map<ParamAction, Button> paActions = new LinkedHashMap<>();
    private final Set<Button> paDenied = new HashSet<>();
    private final Set<String> paDeniedKeys = new HashSet<>();

    @FXML
    private AnchorPane apMain;
    @FXML
    private Label lblStatus, lblRelated;
    @FXML
    private HBox hbButtons, hbActions;
    @FXML
    private Button btnNew, btnBrowse, btnUpdate, btnSave, btnCancel, btnActivate, btnHistory, btnClose;
    @FXML
    private TextField txtSearch;
    @FXML
    private GridPane fieldGrid;
    @FXML
    private VBox relatedBox;
    @FXML
    private TableView<List<String>> tblRelated;

    /** The parameter this screen edits. */
    protected abstract ParamRecord createRecord(ParamControllers foControllers) throws Exception;

    @Override
    public void setGRider(GRiderCAS foApp) {
        poApp = foApp;
    }

    @Override
    public void setIndustryID(String fsIndustryId) {
    }

    @Override
    public void setCompanyID(String fsCompanyId) {
    }

    @Override
    public void setCategoryID(String fsCategoryId) {
    }

    @Override
    public void setOnClose(Runnable foOnClose) {
        poOnClose = foOnClose;
    }

    @Override
    public boolean hasUnsavedChanges() {
        return poRecord != null && isEditing();
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try {
            poRecord = createRecord(new ParamControllers(poApp, null));
            poRecord.setRecordStatus(poRecord.browseStatus());
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Unable to start the parameter.", ex);
            ShowMessageFX.Error(MiscUtil.getException(ex), "Parameter", "Unable to start the parameter.");
            return;
        }
        poForm = poRecord.form();
        buildFields();
        buildActions();

        btnNew.setOnAction(e -> newRecord());
        btnBrowse.setOnAction(e -> browse(txtSearch.getText()));
        btnUpdate.setOnAction(e -> update());
        btnSave.setOnAction(e -> save());
        btnCancel.setOnAction(e -> cancel());
        btnActivate.setOnAction(e -> toggleActive());
        btnHistory.setOnAction(e -> history());
        btnClose.setOnAction(e -> close());
        hint(btnNew, "Ctrl+N");
        hint(btnBrowse, "Ctrl+O");
        hint(btnUpdate, "Ctrl+E");
        hint(btnSave, "Ctrl+S");
        hint(btnCancel, "Esc");
        hint(btnActivate, null);
        hint(btnHistory, null);
        hint(btnClose, null);

        txtSearch.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.F3) {
                browse(txtSearch.getText());
                e.consume();
            }
        });
        apMain.addEventFilter(KeyEvent.KEY_PRESSED, this::onKey);

        ScreenAccess loAccess = ScreenAccess.of(poApp, this)
                .action("NEW", btnNew)
                .action("UPDATE", btnUpdate)
                .action("ACTIVATE", btnActivate);
        for (Map.Entry<ParamAction, Button> loEntry : paActions.entrySet()) {
            loAccess.action(loEntry.getKey().getKey(), loEntry.getValue());
        }
        List<String> laDenied = loAccess.apply();
        paDeniedKeys.addAll(laDenied);
        deny(btnNew, "NEW");
        deny(btnUpdate, "UPDATE");
        deny(btnActivate, "ACTIVATE");
        for (Map.Entry<ParamAction, Button> loEntry : paActions.entrySet()) {
            deny(loEntry.getValue(), loEntry.getKey().getKey());
        }
        loadRecord();
        Platform.runLater(this::checkOpen);
    }

    private void deny(Button foButton, String fsKey) {
        if (paDeniedKeys.contains(fsKey)) {
            paDenied.add(foButton);
        }
    }

    /** The parameter's own rule for opening the screen (e.g. only some departments). */
    private void checkOpen() {
        JSONObject loJSON = run(() -> poRecord.canOpen());
        if (!"success".equals(loJSON.get("result"))) {
            warn((String) loJSON.get("message"));
            if (poOnClose != null) {
                poOnClose.run();
            } else if (apMain.getScene() != null) {
                ((Stage) apMain.getScene().getWindow()).close();
            }
        }
    }

    // =====================================================================
    // Fields
    // =====================================================================
    /** Two columns of label-over-field cells, in the form's order; a text area takes a whole row. */
    private void buildFields() {
        ColumnConstraints loColumn = new ColumnConstraints(260, 360, Double.MAX_VALUE);
        loColumn.setHgrow(Priority.ALWAYS);
        ColumnConstraints loColumn2 = new ColumnConstraints(260, 360, Double.MAX_VALUE);
        loColumn2.setHgrow(Priority.ALWAYS);
        fieldGrid.getColumnConstraints().setAll(loColumn, loColumn2);

        int lnRow = 0;
        int lnCol = 0;
        for (FormField loField : poForm.getFields()) {
            Control loControl = createControl(loField);
            paFields.put(loField.getColumn(), loControl);
            Node loCell;
            if (loField.getType() == FieldType.CHECK) {
                VBox loBox = new VBox(loControl);
                loBox.setAlignment(Pos.BOTTOM_LEFT);
                loCell = loBox;
            } else {
                Label loLabel = new Label(loField.getLabel() + (loField.isRequired() && !loField.isReadOnly() ? " *" : ""));
                loLabel.getStyleClass().add("field-label");
                loCell = new VBox(2, loLabel, loControl); //compact: label right above its field
            }
            if (loField.getType() == FieldType.AREA) {
                if (lnCol == 1) {
                    lnRow++;
                }
                fieldGrid.add(loCell, 0, lnRow, 2, 1);
                lnRow++;
                lnCol = 0;
            } else {
                fieldGrid.add(loCell, lnCol, lnRow);
                lnCol++;
                if (lnCol == 2) {
                    lnCol = 0;
                    lnRow++;
                }
            }
        }
    }

    private Control createControl(FormField foField) {
        switch (foField.getType()) {
            case CHECK: {
                CheckBox loCheck = new CheckBox(foField.getLabel());
                loCheck.setOnAction(e -> {
                    if (!pbShowing) {
                        commit(foField, loCheck.isSelected() ? Logical.YES : Logical.NO);
                    }
                });
                return loCheck;
            }
            case DATE: {
                DatePicker loDate = new DatePicker();
                loDate.setMaxWidth(Double.MAX_VALUE);
                loDate.valueProperty().addListener((obs, was, now) -> {
                    if (!pbShowing && isEditing()) {
                        commit(foField, now == null ? "" : now.toString());
                    }
                });
                return loDate;
            }
            case CHOICE: {
                ComboBox<String> loCombo = new ComboBox<>(FXCollections.observableArrayList(foField.getChoices().values()));
                loCombo.setMaxWidth(Double.MAX_VALUE);
                loCombo.setOnAction(e -> {
                    if (!pbShowing && isEditing()) {
                        String lsLabel = loCombo.getValue();
                        commit(foField, lsLabel == null ? "" : foField.choiceCode(lsLabel));
                    }
                });
                return loCombo;
            }
            case AREA: {
                TextArea loArea = new TextArea();
                loArea.setPrefRowCount(3);
                loArea.setWrapText(true);
                textRules(foField, loArea);
                loArea.focusedProperty().addListener((obs, was, now) -> {
                    if (!now && isEditing() && isEditable(foField)) {
                        commit(foField, loArea.getText());
                    }
                });
                //Tab leaves the remarks instead of typing a tab (a TextArea moves focus on Ctrl+Tab)
                loArea.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
                    if (e.getCode() == KeyCode.TAB && !e.isControlDown()) {
                        e.consume();
                        loArea.fireEvent(new KeyEvent(e.getSource(), e.getTarget(), e.getEventType(), e.getCharacter(),
                                e.getText(), e.getCode(), e.isShiftDown(), true, e.isAltDown(), e.isMetaDown()));
                    }
                });
                return loArea;
            }
            default: {
                TextField loText = new TextField();
                loText.setMaxWidth(Double.MAX_VALUE);
                textRules(foField, loText);
                if (foField.getType() == FieldType.NUMBER) {
                    loText.setAlignment(Pos.CENTER_RIGHT);
                }
                if (foField.getType() == FieldType.LOOKUP) {
                    loText.getStyleClass().add("search-field");
                    loText.setTooltip(new Tooltip("Enter or F3: search"));
                    loText.setOnKeyPressed(e -> {
                        if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.F3) {
                            lookup(foField, loText);
                            e.consume();
                        }
                    });
                    //typed text not searched goes back to the record's value
                    loText.focusedProperty().addListener((obs, was, now) -> {
                        if (!now && poRecord != null) {
                            showValue(foField);
                        }
                    });
                } else {
                    loText.focusedProperty().addListener((obs, was, now) -> {
                        if (!now && isEditing() && isEditable(foField)) {
                            commit(foField, loText.getText());
                        }
                    });
                    loText.setOnAction(e -> loText.getParent().requestFocus());
                }
                return loText;
            }
        }
    }

    private static void textRules(FormField foField, TextInputControl foText) {
        if (foField.getMaxLength() > 0) {
            foText.setTextFormatter(new TextFormatter<String>(c
                    -> c.getControlNewText().length() <= foField.getMaxLength() ? c : null));
        }
    }

    /** Saves a field's value into the record; a refused value shows why and is reloaded. */
    private void commit(FormField foField, String fsText) {
        JSONObject loJSON = poRecord.setText(foField.getColumn(), fsText);
        if (!"success".equals(loJSON.get("result"))) {
            warn((String) loJSON.get("message"));
        }
        showValue(foField);
    }

    private void lookup(FormField foField, TextField foText) {
        if (!isEditing() || !isEditable(foField)) {
            return;
        }
        Lookup loLookup = foField.getLookup();
        String lsText = foText.getText() == null ? "" : foText.getText().trim();
        JSONObject loJSON;
        if (lsText.isEmpty()) {
            loJSON = run(() -> poRecord.setLookup(foField.getColumn(), ""));
        } else {
            JSONObject loRow = ShowDialogFX.Search(poApp, loLookup.getSearchSql(poRecord.lookupCondition(foField)), lsText,
                    loLookup.getHeaders(), loLookup.getColumns(), loLookup.getColumns(), 1);
            loJSON = loRow == null ? null : run(() -> poRecord.setLookup(foField.getColumn(), (String) loRow.get(loLookup.getCodeColumn())));
        }
        if (loJSON != null && !"success".equals(loJSON.get("result"))) {
            warn((String) loJSON.get("message"));
        }
        //a lookup can change other fields (a new industry clears the parent account)
        showValues();
        if (loJSON != null && "success".equals(loJSON.get("result"))) {
            foText.getParent().requestFocus();
        }
    }

    private void showValues() {
        for (FormField loField : poForm.getFields()) {
            showValue(loField);
        }
    }

    /** Shows one field's value: a lookup shows the name of its code, a number formatted. */
    private void showValue(FormField foField) {
        Control loControl = paFields.get(foField.getColumn());
        String lsValue = poRecord.getText(foField.getColumn());
        pbShowing = true;
        try {
            switch (foField.getType()) {
                case CHECK:
                    ((CheckBox) loControl).setSelected(Logical.YES.equals(lsValue));
                    break;
                case DATE:
                    ((DatePicker) loControl).setValue(lsValue.isEmpty() ? null : LocalDate.parse(lsValue));
                    break;
                case CHOICE: {
                    @SuppressWarnings("unchecked")
                    ComboBox<String> loCombo = (ComboBox<String>) loControl;
                    String lsLabel = foField.choiceLabel(lsValue);
                    loCombo.setValue(lsLabel.isEmpty() ? null : lsLabel);
                    break;
                }
                case LOOKUP:
                    ((TextInputControl) loControl).setText(lsValue.isEmpty() ? "" : lookupName(foField, lsValue));
                    break;
                case NUMBER:
                    ((TextInputControl) loControl).setText(formatNumber(lsValue, foField.isWholeNumber()));
                    break;
                default:
                    ((TextInputControl) loControl).setText(lsValue);
            }
        } catch (RuntimeException ex) {
            LOG.log(Level.WARNING, "Unable to show " + foField.getColumn(), ex);
        } finally {
            pbShowing = false;
        }
    }

    private void clearValue(FormField foField) {
        Control loControl = paFields.get(foField.getColumn());
        pbShowing = true;
        try {
            if (loControl instanceof CheckBox) {
                ((CheckBox) loControl).setSelected(false);
            } else if (loControl instanceof DatePicker) {
                ((DatePicker) loControl).setValue(null);
            } else if (loControl instanceof ComboBox) {
                ((ComboBox<?>) loControl).setValue(null);
            } else {
                ((TextInputControl) loControl).clear();
            }
        } finally {
            pbShowing = false;
        }
    }

    static String formatNumber(String fsValue, boolean fbWhole) {
        if (fsValue == null || fsValue.trim().isEmpty()) {
            return "";
        }
        try {
            return (fbWhole ? WHOLE : MONEY).format(Double.parseDouble(fsValue.replace(",", "")));
        } catch (NumberFormatException ex) {
            return fsValue;
        }
    }

    private String lookupName(FormField foField, String fsCode) {
        ResultSet loRS = null;
        try {
            loRS = poApp.executeQuery(poRecord.lookupNameSql(foField, SQLUtil.toSQL(fsCode)));
            return loRS != null && loRS.next() ? nvl(loRS.getString(1)) : fsCode;
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "Unable to read a lookup name.", ex);
            return fsCode;
        } finally {
            MiscUtil.close(loRS);
        }
    }

    private boolean isEditable(FormField foField) {
        return foField.isEditable(poRecord.getEditMode() == EditMode.ADDNEW);
    }

    // =====================================================================
    // The parameter's own buttons
    // =====================================================================
    private void buildActions() {
        for (ParamAction loAction : poRecord.actions()) {
            Button loButton = new Button(loAction.getLabel());
            loButton.getStyleClass().add("tool-button");
            loButton.setMnemonicParsing(false);
            FontAwesomeIconView loIcon = new FontAwesomeIconView();
            loIcon.setGlyphName(loAction.getGlyph());
            loIcon.setSize("13");
            loButton.setGraphic(loIcon);
            loButton.setOnAction(e -> runAction(loAction, true));
            hint(loButton, null);
            paActions.put(loAction, loButton);
            hbActions.getChildren().add(loButton);
        }
        hbActions.setManaged(!paActions.isEmpty());
        hbActions.setVisible(!paActions.isEmpty());
    }

    private void runAction(ParamAction foAction, boolean fbAsk) {
        if (fbAsk && foAction.getQuestion() != null
                && !ShowMessageFX.YesNo(null, poForm.getTitle(), foAction.getQuestion())) {
            return;
        }
        JSONObject loJSON = run(() -> foAction.run(poRecord));
        if (check(loJSON)) {
            run(() -> poRecord.reopen());
            loadRecord();
            String lsMessage = (String) loJSON.get("message");
            if (lsMessage != null && !lsMessage.isEmpty()) {
                ShowMessageFX.Information(null, poForm.getTitle(), lsMessage);
            }
        } else {
            loadRecord();
        }
    }

    // =====================================================================
    // Procedures
    // =====================================================================
    private void newRecord() {
        if (!leaveEdit()) {
            return;
        }
        if (check(run(() -> poRecord.newRecord()))) {
            loadRecord();
            focusFirstField();
        }
    }

    private void browse(String fsText) {
        if (isEditing()) {
            warn("Save or cancel the record first.");
            return;
        }
        JSONObject loJSON = run(() -> poRecord.searchRecord(fsText == null ? "" : fsText.trim(), false));
        if (loJSON != null && !"success".equals(loJSON.get("result")) && !"No record loaded.".equals(loJSON.get("message"))) {
            warn((String) loJSON.get("message"));
        }
        loadRecord();
    }

    private void update() {
        if (check(run(() -> poRecord.updateRecord()))) {
            loadRecord();
            focusFirstField();
        }
    }

    private void save() {
        //the field being typed in commits on focus lost; make sure it did
        apMain.requestFocus();
        JSONObject loJSON = run(() -> poRecord.saveRecord());
        if (!check(loJSON)) {
            return;
        }
        run(() -> poRecord.reopen());
        loadRecord();
        ShowMessageFX.Information(null, poForm.getTitle(), "Record saved.");
        ParamAction loNext = poRecord.afterSave();
        if (loNext != null && poRecord.getEditMode() == EditMode.READY && loNext.isShown(poRecord)
                && !paDeniedKeys.contains(loNext.getKey())
                && ShowMessageFX.YesNo(null, poForm.getTitle(), loNext.getQuestion())) {
            runAction(loNext, false);
        }
    }

    private void cancel() {
        if (!isEditing()) {
            return;
        }
        if (!ShowMessageFX.YesNo(null, poForm.getTitle(), "Cancel your changes? They will not be kept.")) {
            return;
        }
        if (poRecord.getEditMode() == EditMode.UPDATE) {
            run(() -> poRecord.reload());
        } else {
            run(() -> {
                poRecord.initialize();
                return null;
            });
        }
        loadRecord();
    }

    private void toggleActive() {
        boolean lbActive = Logical.YES.equals(poRecord.getStatus());
        if (!ShowMessageFX.YesNo(null, poForm.getTitle(), (lbActive ? "Deactivate" : "Activate") + " this record?")) {
            return;
        }
        if (check(run(() -> lbActive ? poRecord.deactivateRecord() : poRecord.activateRecord()))) {
            run(() -> poRecord.reopen());
        }
        loadRecord();
    }

    private void history() {
        try {
            poRecord.showHistory();
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Unable to show the history.", ex);
            warn(MiscUtil.getException(ex));
        }
    }

    private void close() {
        if (isEditing() && !ShowMessageFX.YesNo(null, poForm.getTitle(), "Close without saving? Your changes will not be kept.")) {
            return;
        }
        if (poOnClose != null) {
            poOnClose.run();
        } else if (apMain.getScene() != null) {
            ((Stage) apMain.getScene().getWindow()).close();
        }
    }

    /** Asks before leaving a record being edited; true when it may be left. */
    private boolean leaveEdit() {
        return !isEditing()
                || ShowMessageFX.YesNo(null, poForm.getTitle(), "Discard the changes to this record?");
    }

    // =====================================================================
    // Showing the record
    // =====================================================================
    private void loadRecord() {
        int lnMode = poRecord.getEditMode();
        boolean lbLoaded = lnMode == EditMode.READY || lnMode == EditMode.ADDNEW || lnMode == EditMode.UPDATE;
        boolean lbEditing = lnMode == EditMode.ADDNEW || lnMode == EditMode.UPDATE;

        for (FormField loField : poForm.getFields()) {
            Control loControl = paFields.get(loField.getColumn());
            if (lbLoaded) {
                showValue(loField);
            } else {
                clearValue(loField);
            }
            boolean lbEditable = lbEditing && isEditable(loField);
            if (loControl instanceof TextInputControl) {
                ((TextInputControl) loControl).setEditable(lbEditable);
                loControl.getStyleClass().remove("read-only");
                if (!lbEditable) {
                    loControl.getStyleClass().add("read-only");
                }
                loControl.setFocusTraversable(lbEditable);
            } else {
                loControl.setDisable(!lbEditable);
            }
        }
        txtSearch.setText(lbLoaded && !lbEditing ? poRecord.getText(poForm.getNameColumn()) : "");
        txtSearch.setDisable(lbEditing);

        String lsStatus = poRecord.getStatus();
        lblStatus.getStyleClass().removeAll("status-active", "status-inactive", "status-edit");
        if (lnMode == EditMode.ADDNEW) {
            lblStatus.setText("NEW");
            lblStatus.getStyleClass().add("status-edit");
        } else if (lnMode == EditMode.UPDATE) {
            lblStatus.setText("EDITING");
            lblStatus.getStyleClass().add("status-edit");
        } else if (lnMode == EditMode.READY) {
            lblStatus.setText(poRecord.statusName(lsStatus));
            lblStatus.getStyleClass().add(poRecord.isStatusActive(lsStatus) ? "status-active" : "status-inactive");
        } else {
            lblStatus.setText("");
        }
        lblStatus.setVisible(!lblStatus.getText().isEmpty());
        lblStatus.setManaged(lblStatus.isVisible());

        boolean lbReady = lnMode == EditMode.READY;
        show(btnNew, !lbEditing);
        show(btnBrowse, !lbEditing);
        show(btnUpdate, lbReady && poRecord.canUpdate());
        show(btnSave, lbEditing);
        show(btnCancel, lbEditing);
        show(btnActivate, lbReady && poRecord.hasActivation());
        setButtonText(btnActivate, Logical.YES.equals(lsStatus) ? "Deactivate" : "Activate");
        icon(btnActivate).setGlyphName(Logical.YES.equals(lsStatus) ? "TOGGLE_OFF" : "TOGGLE_ON");
        for (Map.Entry<ParamAction, Button> loEntry : paActions.entrySet()) {
            show(loEntry.getValue(), lbReady && loEntry.getKey().isShown(poRecord));
        }
        show(btnHistory, lbReady && poRecord.hasHistory());
        showRelated(lbLoaded);
    }

    private void showRelated(boolean fbLoaded) {
        RelatedList loList = null;
        if (fbLoaded) {
            try {
                loList = poRecord.relatedList();
            } catch (SQLException ex) {
                LOG.log(Level.WARNING, "Unable to read the related list.", ex);
            }
        }
        relatedBox.setVisible(loList != null);
        relatedBox.setManaged(loList != null);
        if (loList == null) {
            tblRelated.getItems().clear();
            return;
        }
        lblRelated.setText(loList.getTitle());
        List<TableColumn<List<String>, String>> laColumns = new ArrayList<>();
        for (int lnCtr = 0; lnCtr < loList.getHeaders().size(); lnCtr++) {
            final int lnIndex = lnCtr;
            TableColumn<List<String>, String> loColumn = new TableColumn<>(loList.getHeaders().get(lnCtr));
            loColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                    lnIndex < c.getValue().size() ? nvl(c.getValue().get(lnIndex)) : ""));
            loColumn.setSortable(false);
            laColumns.add(loColumn);
        }
        tblRelated.getColumns().setAll(laColumns);
        tblRelated.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblRelated.setPlaceholder(new Label("Nothing to show"));
        tblRelated.setItems(FXCollections.observableArrayList(loList.getRows()));
    }

    private void show(Button foButton, boolean fbShow) {
        boolean lbShow = fbShow && !paDenied.contains(foButton);
        foButton.setVisible(lbShow);
        foButton.setManaged(lbShow);
    }

    private void focusFirstField() {
        for (FormField loField : poForm.getFields()) {
            if (isEditable(loField)) {
                paFields.get(loField.getColumn()).requestFocus();
                return;
            }
        }
    }

    private boolean isEditing() {
        int lnMode = poRecord.getEditMode();
        return lnMode == EditMode.ADDNEW || lnMode == EditMode.UPDATE;
    }

    private void onKey(KeyEvent e) {
        Button loButton = null;
        if (e.isShortcutDown() && e.getCode() == KeyCode.N) {
            loButton = btnNew;
        } else if (e.isShortcutDown() && e.getCode() == KeyCode.O) {
            loButton = btnBrowse;
        } else if (e.isShortcutDown() && e.getCode() == KeyCode.E) {
            loButton = btnUpdate;
        } else if (e.isShortcutDown() && e.getCode() == KeyCode.S) {
            loButton = btnSave;
        } else if (e.getCode() == KeyCode.ESCAPE && isEditing()) {
            loButton = btnCancel;
        }
        if (loButton != null && loButton.isVisible() && !loButton.isDisabled()) {
            e.consume();
            loButton.fire();
        }
    }

    // =====================================================================
    // Helpers
    // =====================================================================
    private interface Call {

        JSONObject run() throws Exception;
    }

    /** Runs a controller call; a failure becomes an error result (and is logged). */
    @SuppressWarnings("unchecked")
    private JSONObject run(Call foCall) {
        try {
            JSONObject loJSON = foCall.run();
            return loJSON == null ? new JSONObject() : loJSON;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Parameter call failed.", ex);
            //a failed status change can leave a transaction open
            try {
                if (poApp != null) {
                    poApp.rollbackTrans();
                }
            } catch (Exception ex1) {
                LOG.log(Level.FINE, "Rollback after a failure.", ex1);
            }
            JSONObject loJSON = new JSONObject();
            loJSON.put("result", "error");
            loJSON.put("message", MiscUtil.getException(ex));
            return loJSON;
        }
    }

    /** True on success; else shows the message. */
    private boolean check(JSONObject foJSON) {
        if (foJSON != null && "success".equals(foJSON.get("result"))) {
            return true;
        }
        warn(foJSON == null || foJSON.get("message") == null ? "Unable to continue." : (String) foJSON.get("message"));
        return false;
    }

    private void warn(String fsMessage) {
        ShowMessageFX.Warning(null, poForm == null ? "Parameter" : poForm.getTitle(), nvl(fsMessage));
    }

    /**
     * Draws a footer button as icon, text and its shortcut in grey ("Update
     * Ctrl+E"); the text stays in a label so it can change (Activate /
     * Deactivate).
     */
    private static void hint(Button foButton, String fsShortcut) {
        Label loText = new Label(foButton.getText());
        loText.getStyleClass().add("button-text");
        HBox loBox = new HBox(7);
        loBox.setAlignment(Pos.CENTER_LEFT);
        if (foButton.getGraphic() != null) {
            loBox.getChildren().add(foButton.getGraphic());
        }
        loBox.getChildren().add(loText);
        if (fsShortcut != null) {
            Label loKey = new Label(fsShortcut);
            loKey.getStyleClass().add("key-hint");
            loBox.getChildren().add(loKey);
            foButton.setTooltip(new Tooltip(foButton.getText() + " (" + fsShortcut + ")"));
        }
        foButton.setUserData(loText);
        foButton.setGraphic(loBox);
        foButton.setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
    }

    private static void setButtonText(Button foButton, String fsText) {
        foButton.setText(fsText);
        if (foButton.getUserData() instanceof Label) {
            ((Label) foButton.getUserData()).setText(fsText);
        }
    }

    private static FontAwesomeIconView icon(Button foButton) {
        return (FontAwesomeIconView) ((HBox) foButton.getGraphic()).getChildren().get(0);
    }

    private static String nvl(String fsValue) {
        return fsValue == null ? "" : fsValue;
    }
}
