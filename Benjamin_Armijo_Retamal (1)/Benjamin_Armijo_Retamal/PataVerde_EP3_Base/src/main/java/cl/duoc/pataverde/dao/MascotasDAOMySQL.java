package cl.duoc.pataverde.dao;

import cl.duoc.pataverde.conexion.ConexionBD;
import cl.duoc.pataverde.model.Gato;
import cl.duoc.pataverde.model.Mascota;
import cl.duoc.pataverde.model.Perro;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MascotasDAOMySQL implements MascotaDAO{

    @Override
    public List<Mascota> obtenerTodos() throws PersistenciaException {

        List<Mascota> mascotas = new ArrayList<>();

        String sql = "SELECT * FROM mascota";

        try(Connection cn = ConexionBD.getConnection();
            PreparedStatement ps = cn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

               Mascota mascota;


                if (rs.getInt("id_tipo")==1 ) {


                    Gato gato = new Gato(

                            rs.getString("nombre"),
                            rs.getInt("edad"),
                            rs.getDouble("peso"),
                            rs.getBoolean("vive_exterior")
                    );


                }

                else {

                    Perro perro= new Perro(

                            rs.getString("nombre"),
                            rs.getInt("edad"),
                            rs.getDouble("peso"),
                            rs.getString("raza"),
                            rs.getBoolean("vacunado"),
                            rs.getBoolean("disponible_adopcion")

                    );

                    mascota = perro;

                    mascota.setId(rs.getInt("id"));
                    mascotas.add(mascota);
                }

            }

        }
        catch (SQLException e) {
            throw new PersistenciaException("Error al obtener las mascotas", e);
        }
        return mascotas;
    }

    @Override
    public void insertar(Mascota mascota) throws PersistenciaException {

        String sql = """
                INSERT INTO mascota
                (id_tipo, nombre, edad, peso, vive_exterior,
                 raza, disponible_adopcion)
                 VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            asignarParametros(ps, mascota);
            ps.executeUpdate();
        }
        catch (SQLException e) {
            throw new PersistenciaException("Error al insertar las mascotas", e);
        }

    }

    @Override
    public void actualizar(Mascota mascota) throws PersistenciaException {

        String sql = """
                UPDATE mascota
                SET id_tipo = ?,nombre = ?, edad = ?, peso = ?, vive_exterior = ?,
                raza = ?, disponible_adopcion = ?
                WHERE id = ?
                """;

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            asignarParametros(ps, mascota);
            ps.setInt(8, mascota.getId());
            ps.executeUpdate();
        }
        catch(SQLException e) {
            throw new PersistenciaException("Error al actualizar las mascotas", e);
        }

    }

    @Override
    public void eliminar(int id) throws PersistenciaException {

        String sql = """
                DELETE FROM mascota WHERE id = ?
                """;

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
        catch(SQLException e) {
            throw new PersistenciaException("Error al eliminar las mascotas", e);
        }

    }

    private void asignarParametros(PreparedStatement ps, Mascota mascota) throws SQLException {

        ps.setString(2,  mascota.getNombre());
        ps.setInt(3,  mascota.getEdad());
        ps.setDouble(4,  mascota.getPeso());

        if(mascota instanceof Gato gato) {

            ps.setInt(1, 1);
            ps.setInt(5, gato.isViveExterior() ? 1 : 0);
            ps.setNull(6, Types.NUMERIC);
            ps.setNull(7, Types.NUMERIC);
        }

        else if(mascota instanceof Perro perro) {

            ps.setInt(1, 2);
            ps.setNull(5, Types.NUMERIC);
            ps.setString(6, perro.getRaza());
            ps.setInt(7, perro.isDisponibleAdopcion() ? 1 : 0);
        }
    }
}
