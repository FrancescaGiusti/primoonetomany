package it.prova.primoonetomany.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import it.prova.primoonetomany.connection.MyConnection;
import it.prova.primoonetomany.model.Articolo;
import it.prova.primoonetomany.model.Negozio;

public class NegozioDAO {

	public List<Negozio> list() {

		List<Negozio> result = new ArrayList<Negozio>();
		Negozio negozioTemp = null;

		try (Connection c = MyConnection.getConnection();
				Statement s = c.createStatement();
				ResultSet rs = s.executeQuery("select * from negozio a ")) {

			while (rs.next()) {
				negozioTemp = new Negozio();
				negozioTemp.setId(rs.getLong("id"));
				negozioTemp.setNome(rs.getString("nome"));
				negozioTemp.setIndirizzo(rs.getString("indirizzo"));
				negozioTemp.setDataApertura(
						rs.getDate("dataapertura") != null ? rs.getDate("dataapertura").toLocalDate() : null);

				result.add(negozioTemp);
			}

		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException(e);
		}
		return result;
	}

	public Negozio findById(Long idNegozioInput) {

		if (idNegozioInput == null || idNegozioInput < 1)
			throw new RuntimeException("Impossibile caricare Negozio: id mancante!");

		Negozio result = null;
		try (Connection c = MyConnection.getConnection();
				PreparedStatement ps = c.prepareStatement("select * from negozio i where i.id=?")) {

			ps.setLong(1, idNegozioInput);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					result = new Negozio();
					result.setId(rs.getLong("id"));
					result.setNome(rs.getString("nome"));
					result.setIndirizzo(rs.getString("indirizzo"));
					result.setDataApertura(
							rs.getDate("dataapertura") != null ? rs.getDate("dataapertura").toLocalDate() : null);

				} else {
					result = null;
				}
			} // niente catch qui

		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException(e);
		}
		return result;
	}

	public int insert(Negozio negozioInput) {

		if (negozioInput == null)
			throw new RuntimeException("Impossibile inserire Negozio: input mancante!");

		int result = 0;
		try (Connection c = MyConnection.getConnection();
				PreparedStatement ps = c
						.prepareStatement("INSERT INTO negozio (nome, indirizzo, dataapertura) VALUES (?, ?, ?)")) {

			ps.setString(1, negozioInput.getNome());
			ps.setString(2, negozioInput.getIndirizzo());
			java.sql.Date dateParsedForSQL = java.sql.Date.valueOf(negozioInput.getDataApertura());
			ps.setDate(3, dateParsedForSQL);

			result = ps.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException(e);
		}
		return result;
	}

	// TODO
	public int update(Negozio negozioInput) throws SQLException {
		int result = 0;
        if (negozioInput.getId() == null || negozioInput.getId() < 1){ return 0;}
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("update negozio set nome= ?, indirizzo=?, dataapertura=? where id=?")) {

            ps.setString(1, negozioInput.getNome());
            ps.setString(2, negozioInput.getIndirizzo());
            java.sql.Date dateParsedForSQL = java.sql.Date.valueOf(negozioInput.getDataApertura());
            ps.setDate(3, dateParsedForSQL);
            ps.setLong(4, negozioInput.getId());
            result = ps.executeUpdate();
            }catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        return result;
	}

	public int delete(Long idToDelete) {
        int result = -1;
        if (idToDelete == null || idToDelete < 1){ return 0;}
        try (Connection c = MyConnection.getConnection();
             PreparedStatement psNegozio = c.prepareStatement("delete from negozio where id=?");
             PreparedStatement psArticoli = c.prepareStatement("delete from articolo where negozio_id=?")
             ) {
           psArticoli.setLong(1, idToDelete);
            psArticoli.executeUpdate();
            psNegozio.setLong(1, idToDelete);
            result = psNegozio.executeUpdate();
        }catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        return result;
	}

	public List<Negozio> findAllByIniziali(String inizialeInput) {
        List<Negozio> result = new ArrayList<>();

        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("select * from negozio i where LOWER(i.nome) like ?")) {
            ps.setString(1, inizialeInput.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Negozio negozio = new Negozio();
                    negozio.setId(rs.getLong("id"));
                    negozio.setNome(rs.getString("nome"));
                    negozio.setIndirizzo(rs.getString("indirizzo"));
                    negozio.setDataApertura(
                            rs.getDate("dataapertura") != null ? rs.getDate("dataapertura").toLocalDate() : null);
                    result.add(negozio);

                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        return result;
	}

    // prende negozioInput e grazie al suo id va sulla tabella articoli e poi
    // ad ogni iterazione sul resultset aggiunge agli articoli di negozioInput
    public void populateArticoli(Negozio negozioInput) throws SQLException {
        List<Articolo> articoliNegozio = negozioInput.getArticoli();
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("select a.*, n.id AS n_id,n.nome AS n_nome,n.indirizzo AS n_indirizzo, n.dataapertura from articolo a join negozio n on a.negozio_id = n.id where a.negozio_id=?")) {
            ps.setLong(1, negozioInput.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Articolo temp = new Articolo();
                    temp.setNome(rs.getString("nome"));
                    temp.setMatricola(rs.getString("matricola"));
                    temp.setId(rs.getLong("id"));

                    Negozio negozio = new Negozio();
                    negozio.setId(rs.getLong("n_id"));
                    negozio.setNome(rs.getString("n_nome"));
                    negozio.setIndirizzo(rs.getString("n_indirizzo"));
                    negozio.setDataApertura(
                            rs.getDate("dataapertura") != null ? rs.getDate("dataapertura").toLocalDate() : null);
                    temp.setNegozio(negozio);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

}
