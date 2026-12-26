package ph.com.guanzongroup.cas.param.services;

import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.cas.param.model.Model_Category_Level4;
import ph.com.guanzongroup.cas.param.model.Model_Category_Level3;
import ph.com.guanzongroup.cas.param.model.Model_Category_Level2;
import ph.com.guanzongroup.cas.param.model.Model_Branch_Cluster_Delivery;
import ph.com.guanzongroup.cas.param.model.Model_Branch_Cluster;
import ph.com.guanzongroup.cas.param.model.Model_Branch_Others;
import ph.com.guanzongroup.cas.param.model.Model_Branch_Area;
import ph.com.guanzongroup.cas.param.model.Model_Branch;
import ph.com.guanzongroup.cas.param.model.Model_Account_Chart;
import ph.com.guanzongroup.cas.param.model.Model_Account_ChartX;
import ph.com.guanzongroup.cas.param.model.Model_Affiliated_Company;
import ph.com.guanzongroup.cas.param.model.Model_Banks;
import ph.com.guanzongroup.cas.param.model.Model_Banks_Branch;
import ph.com.guanzongroup.cas.param.model.Model_Barangay;
import ph.com.guanzongroup.cas.param.model.Model_Bin;
import ph.com.guanzongroup.cas.param.model.Model_Category;
import ph.com.guanzongroup.cas.param.model.Model_Color;
import ph.com.guanzongroup.cas.param.model.Model_Color_Detail;
import ph.com.guanzongroup.cas.param.model.Model_Country;
import ph.com.guanzongroup.cas.param.model.Model_Inv_Location;
import ph.com.guanzongroup.cas.param.model.Model_Inv_Type;
import ph.com.guanzongroup.cas.param.model.Model_Inventory_Count_Type;
import ph.com.guanzongroup.cas.param.model.Model_Made;
import ph.com.guanzongroup.cas.param.model.Model_Measure;
import ph.com.guanzongroup.cas.param.model.Model_Model;
import ph.com.guanzongroup.cas.param.model.Model_Model_Variant;
import ph.com.guanzongroup.cas.param.model.Model_Project;
import ph.com.guanzongroup.cas.param.model.Model_Province;
import ph.com.guanzongroup.cas.param.model.Model_Region;
import ph.com.guanzongroup.cas.param.model.Model_Relationship;
import ph.com.guanzongroup.cas.param.model.Model_Section;
import ph.com.guanzongroup.cas.param.model.Model_Tax_Code;
import ph.com.guanzongroup.cas.param.model.Model_TownCity;
import ph.com.guanzongroup.cas.param.model.Model_Transaction_Account_Chart;
import ph.com.guanzongroup.cas.param.model.Model_Unit_Conversion;
import ph.com.guanzongroup.cas.param.model.Model_Warehouse;
import ph.com.guanzongroup.cas.param.model.Model_Insurance_Type;
import ph.com.guanzongroup.cas.param.model.Model_xxxTransactionSource;
import ph.com.guanzongroup.cas.param.model.Model_xxxTransactionSourceTable;
import ph.com.guanzongroup.cas.param.model.Model_Brand;
import ph.com.guanzongroup.cas.param.model.Model_Company;
import ph.com.guanzongroup.cas.param.model.Model_Department;
import ph.com.guanzongroup.cas.param.model.Model_Industry;
import ph.com.guanzongroup.cas.param.model.Model_Term;

/**
 * Creates the parameter models (metadata Model_&lt;name&gt;.xml in
 * sys.default.path.metadata).
 *
 * <p>
 * Each call gives a new model. (cas-parameter's ParamModels kept one model
 * per factory, so two controllers built from the same factory edited the
 * same row.)</p>
 */
public class ParamModels {

    private final GRiderCAS poGRider;

    public ParamModels(GRiderCAS foGRider) {
        poGRider = foGRider;
    }

    public Model_Brand Brand() {
        return init(new Model_Brand(), "Model_Brand", "Brand");
    }

    public Model_Company Company() {
        return init(new Model_Company(), "Model_Company", "Company");
    }

    public Model_Department Department() {
        return init(new Model_Department(), "Model_Department", "Department");
    }

    public Model_Industry Industry() {
        return init(new Model_Industry(), "Model_Industry", "Industry");
    }

    public Model_Term Term() {
        return init(new Model_Term(), "Model_Term", "Term");
    }

    public Model_Account_Chart AccountChart() {
        return init(new Model_Account_Chart(), "Model_Account_Chart", "Account_Chart");
    }

    public Model_Account_ChartX AccountChartX() {
        return init(new Model_Account_ChartX(), "Model_Account_Chart", "Account_Chart");
    }

    public Model_Affiliated_Company AffiliatedCompany() {
        return init(new Model_Affiliated_Company(), "Model_Affiliated_Company", "Affiliated_Company");
    }

    public Model_Banks Banks() {
        return init(new Model_Banks(), "Model_Banks", "Banks");
    }

    public Model_Banks_Branch BanksBranch() {
        return init(new Model_Banks_Branch(), "Model_Banks_Branches", "Banks_Branches");
    }

    public Model_Barangay Barangay() {
        return init(new Model_Barangay(), "Model_Barangay", "Barangay");
    }

    public Model_Bin Bin() {
        return init(new Model_Bin(), "Model_Bin", "Bin");
    }

    public Model_Category Category() {
        return init(new Model_Category(), "Model_Category", "Category");
    }

    public Model_Color Color() {
        return init(new Model_Color(), "Model_Color", "Color");
    }

    public Model_Color_Detail ColorDetail() {
        return init(new Model_Color_Detail(), "Model_Color_Detail", "Color_Detail");
    }

    public Model_Country Country() {
        return init(new Model_Country(), "Model_Country", "Country");
    }

    public Model_Inv_Location InventoryLocation() {
        return init(new Model_Inv_Location(), "Model_Inv_Location", "Inv_Location");
    }

    public Model_Inv_Type InventoryType() {
        return init(new Model_Inv_Type(), "Model_Inv_Type", "Inv_Type");
    }

    public Model_Inventory_Count_Type InventoryCountType() {
        return init(new Model_Inventory_Count_Type(), "Model_Inventory_Count_Type", "Inventory_Count_Type");
    }

    public Model_Made Made() {
        return init(new Model_Made(), "Model_Made", "Made");
    }

    public Model_Measure Measurement() {
        return init(new Model_Measure(), "Model_Measure", "Measure");
    }

    public Model_Model Model() {
        return init(new Model_Model(), "Model_Model", "Model");
    }

    public Model_Model_Variant ModelVariant() {
        return init(new Model_Model_Variant(), "Model_Model_Variant", "Model_Variant");
    }

    public Model_Project Project() {
        return init(new Model_Project(), "Model_Project", "Project");
    }

    public Model_Province Province() {
        return init(new Model_Province(), "Model_Province", "Province");
    }

    public Model_Region Region() {
        return init(new Model_Region(), "Model_Region", "Region");
    }

    public Model_Relationship Relationship() {
        return init(new Model_Relationship(), "Model_Relationship", "Relationship");
    }

    public Model_Section Section() {
        return init(new Model_Section(), "Model_Section", "Section");
    }

    public Model_Tax_Code TaxCode() {
        return init(new Model_Tax_Code(), "Model_Tax_Code", "Tax_Code");
    }

    public Model_TownCity TownCity() {
        return init(new Model_TownCity(), "Model_TownCity", "TownCity");
    }

    public Model_Transaction_Account_Chart TransactionAccountChart() {
        return init(new Model_Transaction_Account_Chart(), "Model_Transaction_Account_Chart", "Transaction_Account_Chart");
    }

    public Model_Unit_Conversion UnitConversion() {
        return init(new Model_Unit_Conversion(), "Model_Unit_Conversion", "Unit_Conversion");
    }

    public Model_Warehouse Warehouse() {
        return init(new Model_Warehouse(), "Model_Warehouse", "Warehouse");
    }

    // ---- added 2026-11-29 for cas-invx / cas-po (were only in cas-parameter) ----

    public Model_Branch Branch() {
        return init(new Model_Branch(), "Model_Branch", "Branch");
    }

    public Model_Branch_Area BranchArea() {
        return init(new Model_Branch_Area(), "Model_Branch_Area", "Branch_Area");
    }

    public Model_Branch_Others BranchOthers() {
        return init(new Model_Branch_Others(), "Model_Branch_Others", "Branch_Others");
    }

    public Model_Branch_Cluster BranchCluster() {
        return init(new Model_Branch_Cluster(), "Model_Branch_Cluster", "Branch_Cluster");
    }

    public Model_Branch_Cluster_Delivery BranchClusterDelivery() {
        return init(new Model_Branch_Cluster_Delivery(), "Model_Branch_Cluster_Delivery", "Branch_Cluster_Delivery");
    }

    public Model_Category_Level2 Category2() {
        return init(new Model_Category_Level2(), "Model_Category_Level2", "Category_Level2");
    }

    public Model_Category_Level3 Category3() {
        return init(new Model_Category_Level3(), "Model_Category_Level3", "Category_Level3");
    }

    public Model_Category_Level4 Category4() {
        return init(new Model_Category_Level4(), "Model_Category_Level4", "Category_Level4");
    }

    /** Insurance types (Insurance_Type; from cas-parameter, 2026-12-05). */
    public Model_Insurance_Type InsuranceType() {
        return init(new Model_Insurance_Type(), "Model_Insurance_Type", "Insurance_Type");
    }

    public Model_xxxTransactionSource TransactionSource() {
        return init(new Model_xxxTransactionSource(), "Model_xxxTransactionSource", "xxxTransactionSource");
    }

    public Model_xxxTransactionSourceTable TransactionSourceTable() {
        return init(new Model_xxxTransactionSourceTable(), "Model_xxxTransactionSourceTable", "xxxTransactionSourceTable");
    }

    private <T extends Model> T init(T foModel, String fsXml, String fsTable) {
        if (poGRider == null) {
            throw new IllegalStateException("ParamModels: the application driver is not set.");
        }
        foModel.setApplicationDriver(poGRider);
        foModel.setXML(fsXml);
        foModel.setTableName(fsTable);
        foModel.initialize();
        return foModel;
    }
}
