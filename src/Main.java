import com.microsoft.sqlserver.jdbc.SQLServerDataSource;

import java.sql.*;
import java.util.Scanner;

//SQL

//CREATE PROCEDURE sp_UnesiPolaznika
//        @Ime NVARCHAR(100),
//@Prezime NVARCHAR(100)
//AS
//        BEGIN
//INSERT INTO Polaznik (Ime, Prezime)
//VALUES (@Ime, @Prezime);
//END;
//GO
//
//CREATE PROCEDURE sp_UnesiProgram
//        @Naziv NVARCHAR(100),
//@CSVET INT
//        AS
//BEGIN
//INSERT INTO ProgramObrazovanja (Naziv, CSVET)
//VALUES (@Naziv, @CSVET);
//END;
//GO
//
//CREATE PROCEDURE sp_UpisiPolaznika
//@IDPolaznik INT,
//@IDProgramObrazovanja INT
//        AS
//BEGIN
//INSERT INTO Upis (IDPolaznik, IDProgramObrazovanja)
//VALUES (@IDPolaznik, @IDProgramObrazovanja);
//END;
//GO
//
//CREATE PROCEDURE sp_PrebaciPolaznika
//@IDPolaznik INT,
//@StariProgramID INT,
//@NoviProgramID INT
//        AS
//BEGIN
//UPDATE Upis
//SET IDProgramObrazovanja = @NoviProgramID
//        WHERE IDPolaznik = @IDPolaznik
//AND IDProgramObrazovanja = @StariProgramID;
//END;
//GO
//
//CREATE PROCEDURE sp_IspisPoProgramu
//@ProgramObrazovanjaID INT
//AS
//        BEGIN
//SELECT
//p.Ime,
//p.Prezime,
//pr.Naziv,
//pr.CSVET
//FROM Upis u
//INNER JOIN Polaznik p
//ON u.IDPolaznik = p.PolaznikID
//INNER JOIN ProgramObrazovanja pr
//ON u.IDProgramObrazovanja = pr.ProgramObrazovanjaID
//WHERE pr.ProgramObrazovanjaID = @ProgramObrazovanjaID;
//END;
//GO




public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static SQLServerDataSource dataSource;

    public static void main(String[] args) {

        // inicijalizacija DataSource-a
        dataSource = createDataSource();

        while (true) {
            System.out.println("\n-----MOLIMO IZABERITE OPCIJU IZ IZBORNIKA (1-5):-----");
            System.out.println("1. Unesite novog polaznika");
            System.out.println("2. Unesite novi program obrazovanja");
            System.out.println("3. Upišite polaznika na program");
            System.out.println("4. Prebacite polaznika na drugi program");
            System.out.println("5. Ispišite polaznika po programu");
            System.out.println("0. Izlaz");

            int izbor = Integer.parseInt(scanner.nextLine());

            switch (izbor) {
                case 1:
                    unesiPolaznika();
                    break;
                case 2:
                    unesiProgram();
                    break;
                case 3:
                    upisiPolaznikaUProgramObrazovanja();
                    break;
                case 4:
                    prebaciPolaznikaProgramObrazovanja();
                    break;
                case 5:
                    ispisPoProgramuObrazovanja();
                    break;
                case 0:
                    System.out.println("Izlazak iz programa!");
                    return;
                default:
                    System.out.println("Niste odabrali ni jednu od Ponuđenih opcija.");
            }

        }
    }


    private static SQLServerDataSource createDataSource() {
        SQLServerDataSource ds = new SQLServerDataSource();
        ds.setServerName("localhost");
        ds.setDatabaseName("JavaAdv");
        ds.setUser("sa");
        ds.setPassword("SQL");
        ds.setEncrypt(false);
        return ds;
    }

    //Metoda za Unos polaznika preko Imena i prezimena
    private static void unesiPolaznika() {
        System.out.print("Unesite Ime Polaznika: ");
        String ime = scanner.nextLine();
        System.out.print("Unesite Prezime Polaznika: ");
        String prezime = scanner.nextLine();

        try (Connection conn = dataSource.getConnection();
             CallableStatement stmt =
                     conn.prepareCall("{call sp_UnesiPolaznika(?, ?)}")) {

            stmt.setString(1, ime);
            stmt.setString(2, prezime);
            stmt.execute();

            System.out.println("Polaznik uspješno dodan.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    private static void unesiProgram() {
        System.out.println("Unesite Naziv programa: ");
        String naziv = scanner.nextLine();
        System.out.println("Unesite CSVET bodove za prethodno unešeni program: ");
        int csvet = Integer.parseInt(scanner.nextLine());

        try (Connection conn = dataSource.getConnection();
             CallableStatement stmt =
                     conn.prepareCall("{call sp_UnesiProgram(?, ?)}")) {

            stmt.setString(1, naziv);
            stmt.setInt(2, csvet);
            stmt.execute();

            System.out.println("Program uspješno dodan.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    private static void upisiPolaznikaUProgramObrazovanja() {
        System.out.println("Molimo unesite ID polaznika: ");
        int idPolaznik = Integer.parseInt(scanner.nextLine());
        System.out.println("Molimo unesite ID programa za polaznika: ");
        int idProgram = Integer.parseInt(scanner.nextLine());

        Connection conn = null;
        CallableStatement stmt = null;

        try {
            conn = dataSource.getConnection();
            conn.setAutoCommit(false);

            stmt = conn.prepareCall("{call sp_UpisiPolaznika(?, ?)}");
            stmt.setInt(1, idPolaznik);
            stmt.setInt(2, idProgram);
            stmt.execute();

            conn.commit();
            System.out.println("Polaznik uspješno upisan.");

        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback(); // poništavanje transakcije u slučaju greške
                    System.out.println("Greška – transakcija poništena.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }


    private static void prebaciPolaznikaProgramObrazovanja() {
        System.out.print("Unesite ID polaznika za prebačaj: ");
        int idPolaznik = Integer.parseInt(scanner.nextLine());
        System.out.print("Unesite stari program ID: ");
        int stariProgram = Integer.parseInt(scanner.nextLine());
        System.out.print("Unesite snovi program ID: ");
        int noviProgram = Integer.parseInt(scanner.nextLine());

        Connection conn = null;

        try {
            conn = dataSource.getConnection();
            conn.setAutoCommit(false);

            CallableStatement stmt =
                    conn.prepareCall("{call sp_PrebaciPolaznika(?, ?, ?)}");

            stmt.setInt(1, idPolaznik);
            stmt.setInt(2, stariProgram);
            stmt.setInt(3, noviProgram);
            stmt.execute();

            conn.commit();
            System.out.println("Polaznik uspješno prebačen.");

        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
                System.out.println("Greška – transakcija poništena.");
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    private static void ispisPoProgramuObrazovanja() {
        System.out.print("Molimo unesite ID programa Za ISPIS: ");
        int idProgram = Integer.parseInt(scanner.nextLine());

        try (Connection conn = dataSource.getConnection();
             CallableStatement stmt =
                     conn.prepareCall("{call sp_IspisPoProgramu(?)}")) {

            stmt.setInt(1, idProgram);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                System.out.println(
                        rs.getString("Ime") + " " +
                                rs.getString("Prezime") + " | " +
                                rs.getString("Naziv") + " | CSVET: " +
                                rs.getInt("CSVET")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


}
