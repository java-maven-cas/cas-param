package ph.com.guanzongroup.cas.param.services;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.LogWrapper;
import ph.com.guanzongroup.cas.param.controller.CategoryLevel4;
import ph.com.guanzongroup.cas.param.controller.CategoryLevel3;
import ph.com.guanzongroup.cas.param.controller.CategoryLevel2;
import ph.com.guanzongroup.cas.param.controller.BranchCluster;
import ph.com.guanzongroup.cas.param.controller.Branch;
import ph.com.guanzongroup.cas.param.controller.AccountChart;
import ph.com.guanzongroup.cas.param.controller.AffiliatedCompany;
import ph.com.guanzongroup.cas.param.controller.Banks;
import ph.com.guanzongroup.cas.param.controller.BanksBranch;
import ph.com.guanzongroup.cas.param.controller.Barangay;
import ph.com.guanzongroup.cas.param.controller.Bin;
import ph.com.guanzongroup.cas.param.controller.Brand;
import ph.com.guanzongroup.cas.param.controller.Category;
import ph.com.guanzongroup.cas.param.controller.Color;
import ph.com.guanzongroup.cas.param.controller.ColorDetail;
import ph.com.guanzongroup.cas.param.controller.Company;
import ph.com.guanzongroup.cas.param.controller.Country;
import ph.com.guanzongroup.cas.param.controller.Department;
import ph.com.guanzongroup.cas.param.controller.Industry;
import ph.com.guanzongroup.cas.param.controller.InventoryCountType;
import ph.com.guanzongroup.cas.param.controller.InventoryLocation;
import ph.com.guanzongroup.cas.param.controller.InventoryType;
import ph.com.guanzongroup.cas.param.controller.Made;
import ph.com.guanzongroup.cas.param.controller.Measure;
import ph.com.guanzongroup.cas.param.controller.Model;
import ph.com.guanzongroup.cas.param.controller.ModelVariant;
import ph.com.guanzongroup.cas.param.controller.Project;
import ph.com.guanzongroup.cas.param.controller.Province;
import ph.com.guanzongroup.cas.param.controller.BranchArea;
import ph.com.guanzongroup.cas.param.controller.Region;
import ph.com.guanzongroup.cas.param.controller.Relationship;
import ph.com.guanzongroup.cas.param.controller.Section;
import ph.com.guanzongroup.cas.param.controller.TaxCode;
import ph.com.guanzongroup.cas.param.controller.Term;
import ph.com.guanzongroup.cas.param.controller.TownCity;
import ph.com.guanzongroup.cas.param.controller.TransactionAccountChart;
import ph.com.guanzongroup.cas.param.controller.UnitConversion;
import ph.com.guanzongroup.cas.param.controller.Warehouse;
import ph.com.guanzongroup.cas.param.controller.ParamRecord;
import ph.com.guanzongroup.cas.param.controller.InsuranceType;
import ph.com.guanzongroup.cas.param.controller.TransactionSource;
import ph.com.guanzongroup.cas.param.controller.TransactionSourceTable;

/**
 * Creates the parameter controllers, ready to search or start a new record.
 *
 * <p>
 * Same method names as cas-parameter's ParamControllers. Differences: each
 * call gives a new controller, and it starts with no record (cas-parameter's
 * called newRecord() at once).</p>
 */
public class ParamControllers {

    private final GRiderCAS poGRider;
    private final LogWrapper poLogWrapper;

    public ParamControllers(GRiderCAS foGRider, LogWrapper foLogWrapper) {
        poGRider = foGRider;
        poLogWrapper = foLogWrapper;
    }

    public AccountChart AccountChart() throws SQLException, GuanzonException {
        return init(new AccountChart());
    }

    public AffiliatedCompany AffiliatedCompany() throws SQLException, GuanzonException {
        return init(new AffiliatedCompany());
    }

    public Banks Banks() throws SQLException, GuanzonException {
        return init(new Banks());
    }

    public BanksBranch BanksBranch() throws SQLException, GuanzonException {
        return init(new BanksBranch());
    }

    public Barangay Barangay() throws SQLException, GuanzonException {
        return init(new Barangay());
    }

    public Bin Bin() throws SQLException, GuanzonException {
        return init(new Bin());
    }

    public Brand Brand() throws SQLException, GuanzonException {
        return init(new Brand());
    }

    public Category Category() throws SQLException, GuanzonException {
        return init(new Category());
    }

    public Color Color() throws SQLException, GuanzonException {
        return init(new Color());
    }

    public ColorDetail ColorDetail() throws SQLException, GuanzonException {
        return init(new ColorDetail());
    }

    public Company Company() throws SQLException, GuanzonException {
        return init(new Company());
    }

    public Country Country() throws SQLException, GuanzonException {
        return init(new Country());
    }

    public Department Department() throws SQLException, GuanzonException {
        return init(new Department());
    }

    public Industry Industry() throws SQLException, GuanzonException {
        return init(new Industry());
    }

    public InventoryCountType InventoryCountType() throws SQLException, GuanzonException {
        return init(new InventoryCountType());
    }

    public InventoryLocation InventoryLocation() throws SQLException, GuanzonException {
        return init(new InventoryLocation());
    }

    public InventoryType InventoryType() throws SQLException, GuanzonException {
        return init(new InventoryType());
    }

    public Made Made() throws SQLException, GuanzonException {
        return init(new Made());
    }

    public Measure Measurement() throws SQLException, GuanzonException {
        return init(new Measure());
    }

    public Model Model() throws SQLException, GuanzonException {
        return init(new Model());
    }

    public ModelVariant ModelVariant() throws SQLException, GuanzonException {
        return init(new ModelVariant());
    }

    public Project Project() throws SQLException, GuanzonException {
        return init(new Project());
    }

    public Province Province() throws SQLException, GuanzonException {
        return init(new Province());
    }

    public BranchArea BranchArea() throws SQLException, GuanzonException {
        return init(new BranchArea());
    }

    public Region Region() throws SQLException, GuanzonException {
        return init(new Region());
    }

    public Relationship Relationship() throws SQLException, GuanzonException {
        return init(new Relationship());
    }

    public Section Section() throws SQLException, GuanzonException {
        return init(new Section());
    }

    public TaxCode TaxCode() throws SQLException, GuanzonException {
        return init(new TaxCode());
    }

    public Term Term() throws SQLException, GuanzonException {
        return init(new Term());
    }

    public TownCity TownCity() throws SQLException, GuanzonException {
        return init(new TownCity());
    }

    public TransactionAccountChart TransactionAccountChart() throws SQLException, GuanzonException {
        return init(new TransactionAccountChart());
    }

    public UnitConversion UnitConversion() throws SQLException, GuanzonException {
        return init(new UnitConversion());
    }

    public Warehouse Warehouse() throws SQLException, GuanzonException {
        return init(new Warehouse());
    }

    // ---- added 2026-11-29 for cas-invx / cas-po (were only in cas-parameter) ----

    public Branch Branch() throws SQLException, GuanzonException {
        return init(new Branch());
    }

    public BranchCluster BranchCluster() throws SQLException, GuanzonException {
        return init(new BranchCluster());
    }

    public CategoryLevel2 CategoryLevel2() throws SQLException, GuanzonException {
        return init(new CategoryLevel2());
    }

    public CategoryLevel3 CategoryLevel3() throws SQLException, GuanzonException {
        return init(new CategoryLevel3());
    }

    public CategoryLevel4 CategoryLevel4() throws SQLException, GuanzonException {
        return init(new CategoryLevel4());
    }

    /**
     * Insurance types (Insurance_Type; lookups only, no screen yet). From cas-parameter (2026-12-05); its factory
     * kept one per factory and called newRecord() - here a new one per call, without newRecord(), like the others.
     */
    public InsuranceType InsuranceType() throws SQLException, GuanzonException {
        return initParameter(new InsuranceType());
    }

    /** Transaction sources (xxxTransactionSource; lookups only, no screen). As cas-parameter, without newRecord(). */
    public TransactionSource TransactionSource() throws SQLException, GuanzonException {
        return initParameter(new TransactionSource());
    }

    /** Tables of a transaction source (xxxTransactionSourceTable; lookups only, no screen). */
    public TransactionSourceTable TransactionSourceTable() throws SQLException, GuanzonException {
        return initParameter(new TransactionSourceTable());
    }

    private <T extends ph.com.guanzongroup.appdriver.agent.services.Parameter> T initParameter(T foRecord) throws SQLException, GuanzonException {
        if (poGRider == null) {
            throw new IllegalStateException("ParamControllers: the application driver is not set.");
        }
        foRecord.setApplicationDriver(poGRider);
        foRecord.setWithParentClass(false);
        foRecord.setLogWrapper(poLogWrapper);
        foRecord.initialize();
        return foRecord;
    }

    private <T extends ParamRecord> T init(T foRecord) throws SQLException, GuanzonException {
        if (poGRider == null) {
            throw new IllegalStateException("ParamControllers: the application driver is not set.");
        }
        foRecord.setApplicationDriver(poGRider);
        foRecord.setWithParentClass(false);
        foRecord.setLogWrapper(poLogWrapper);
        foRecord.initialize();
        return foRecord;
    }
}
