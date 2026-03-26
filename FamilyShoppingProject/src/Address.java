import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Address {

    private int addressId;
    private String street;
    private String city;
    private String state;
    private String zip;

    private final Connection connection;

    public Address(Connection connection) {
        this.connection = connection;
    }

    public Address(String street, String city, String state, String zip) {
        this.connection = null;
        this.street = street;
        this.city = city;
        this.state = state;
        this.zip = zip;
    }

    
    public int insertAddress(Address address) {
        String sql =
            "INSERT INTO addresses (street, city, state, zip) " +
            "VALUES (?, ?, ?, ?) RETURNING address_id";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, address.getStreet());
            stmt.setString(2, address.getCity());
            stmt.setString(3, address.getState());
            stmt.setString(4, address.getZip());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("address_id");
            }
        } catch (SQLException e) {
            System.out.println("Error inserting address: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    public int getAddressId() { return addressId; }
    public void setAddressId(int addressId) { this.addressId = addressId; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getZip() { return zip; }
    public void setZip(String zip) { this.zip = zip; }

    @Override
    public String toString() {
        return street + ", " + city + ", " + state + " " + zip;
    }
}
