package ph.com.guanzongroup.cas.param.ui;

import java.util.ArrayList;
import java.util.List;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenAction;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenEntry;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenInterface;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenProvider;

/**
 * The parameter screens cas-app opens, by the integsys menu objects
 * (xxxSysMenuOthers.sObjectNm) of the screens they replace. All use the
 * shared ParamScreen.fxml.
 *
 * <p>
 * User access actions: NEW, UPDATE and ACTIVATE (activate / deactivate);
 * Account Chart, Project and Unit Conversion have their status actions
 * instead of ACTIVATE.</p>
 */
public class ParamScreens implements ScreenProvider {

    static final String FXML = "/ph/com/guanzongroup/cas/param/ui/ParamScreen.fxml";
    private static final String INTEGSYS = "ph.com.guanzongroup.integsys.views.";
    private static final ScreenAction[] STANDARD = {
        ScreenAction.of("NEW", "New"),
        ScreenAction.of("UPDATE", "Update"),
        ScreenAction.of("ACTIVATE", "Activate / deactivate")};

    @Override
    public String getModule() {
        return "cas-param";
    }

    @Override
    public List<ScreenEntry> getScreens() {
        List<ScreenEntry> laScreens = new ArrayList<>();
        laScreens.add(entry(AccountChartScreen.class, "AccountChartController",
                ScreenAction.of("NEW", "New"), ScreenAction.of("UPDATE", "Update"), ScreenAction.of("CONFIRM", "Confirm"), ScreenAction.of("VOID", "Void"), ScreenAction.of("DEACTIVATE", "Deactivate")));
        laScreens.add(entry(AffiliatedCompanyScreen.class, "AffiliatedCompanyController", STANDARD));
        laScreens.add(entry(BanksScreen.class, "BanksController", STANDARD));
        laScreens.add(entry(BanksBranchScreen.class, "BanksBranchesController", STANDARD));
        laScreens.add(entry(BarangayScreen.class, "BarangayController", STANDARD));
        laScreens.add(entry(BinScreen.class, "BinController", STANDARD));
        laScreens.add(entry(BrandScreen.class, "BrandController", STANDARD));
        laScreens.add(entry(CategoryScreen.class, "CategoryController", STANDARD));
        laScreens.add(entry(ColorScreen.class, "ColorController", STANDARD));
        laScreens.add(entry(ColorDetailScreen.class, "ColorDetailController", STANDARD));
        laScreens.add(entry(CompanyScreen.class, "CompanyController", STANDARD));
        laScreens.add(entry(CountryScreen.class, "CountryController", STANDARD));
        laScreens.add(entry(DepartmentScreen.class, "DepartmentController", STANDARD));
        laScreens.add(entry(IndustryScreen.class, "IndustryController", STANDARD));
        laScreens.add(entry(InventoryCountTypeScreen.class, "InventoryCountTypeController", STANDARD));
        laScreens.add(entry(InventoryLocationScreen.class, "InventoryLocationController", STANDARD));
        laScreens.add(entry(InventoryTypeScreen.class, "InventoryTypeController", STANDARD));
        laScreens.add(entry(MadeScreen.class, "MadeController", STANDARD));
        laScreens.add(entry(MeasureScreen.class, "MeasureController", STANDARD));
        laScreens.add(entry(ModelScreen.class, "ModelController", STANDARD));
        laScreens.add(entry(ModelVariantScreen.class, "ModelVariantController", STANDARD));
        laScreens.add(entry(ProjectScreen.class, "ProjectController",
                ScreenAction.of("NEW", "New"), ScreenAction.of("UPDATE", "Update"), ScreenAction.of("CONFIRM", "Confirm"), ScreenAction.of("VOID", "Void"), ScreenAction.of("CANCEL", "Cancel project")));
        laScreens.add(entry(ProvinceScreen.class, "ProvinceController", STANDARD));
        laScreens.add(entry(RegionScreen.class, "RegionController", STANDARD));
        laScreens.add(entry(RelationshipScreen.class, "RelationshipController", STANDARD));
        laScreens.add(entry(SectionScreen.class, "SectionController", STANDARD));
        laScreens.add(entry(TaxCodeScreen.class, "TaxCodeController", STANDARD));
        laScreens.add(entry(TermScreen.class, "TermController", STANDARD));
        laScreens.add(entry(TownCityScreen.class, "TownCityController", STANDARD));
        laScreens.add(entry(TransactionAccountChartScreen.class, "TransactionAccountChartController", STANDARD));
        laScreens.add(entry(UnitConversionScreen.class, "UnitConversionController",
                ScreenAction.of("NEW", "New"), ScreenAction.of("UPDATE", "Update"), ScreenAction.of("ACTIVATE", "Activate"), ScreenAction.of("DEACTIVATE", "Deactivate")));
        laScreens.add(entry(WarehouseScreen.class, "WarehouseController", STANDARD));
        return laScreens;
    }

    private static ScreenEntry entry(Class<? extends ScreenInterface> foScreen, String fsIntegsysController,
            ScreenAction... faActions) {
        return ScreenEntry.of(foScreen, FXML, INTEGSYS + fsIntegsysController).withActions(faActions);
    }
}
