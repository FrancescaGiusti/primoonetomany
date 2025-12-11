package it.prova.primoonetomany.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import it.prova.primoonetomany.connection.MyConnection;
import it.prova.primoonetomany.model.Articolo;
import it.prova.primoonetomany.model.Negozio;

public class ArticoloDAO {

	public List<Articolo> list() {

		List<Articolo> result = new ArrayList<Articolo>();

		try (Connection c = MyConnection.getConnection();
				Statement s = c.createStatement();
				// STRATEGIA EAGER FETCHING
				ResultSet rs = s.executeQuery("select * from articolo a inner join negozio n on n.id=a.negozio_id")) {

			while (rs.next()) {
				Articolo articoloTemp = new Articolo();
				articoloTemp.setNome(rs.getString("a.NOME"));
				articoloTemp.setMatricola(rs.getString("matricola"));
				articoloTemp.setId(rs.getLong("a.id"));

				Negozio negozioTemp = new Negozio();
				negozioTemp.setId(rs.getLong("n.id"));
				negozioTemp.setNome(rs.getString("n.nome"));
				negozioTemp.setIndirizzo(rs.getString("indirizzo"));
				negozioTemp.setDataApertura(
						rs.getDate("dataapertura") != null ? rs.getDate("dataapertura").toLocalDate() : null);


				articoloTemp.setNegozio(negozioTemp);
				result.add(articoloTemp);
			}

		} catch (Exception e) {
			e.printStackTrace();
			// rilancio in modo tale da avvertire il chiamante
			throw new RuntimeException(e);
		}
		return result;
	}

	public Articolo findById(Long idArticoloInput) {

		if (idArticoloInput == null || idArticoloInput < 1)
			throw new RuntimeException("Impossibile recuperare Articolo: id mancante!");

		Articolo result = null;
		try (Connection c = MyConnection.getConnection();
				PreparedStatement ps = c.prepareStatement("select * from articolo a where a.id=?")) {

			ps.setLong(1, idArticoloInput);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					result = new Articolo();
					result.setNome(rs.getString("NOME"));
					result.setMatricola(rs.getString("matricola"));
					result.setId(rs.getLong("id"));
				} else {
					result = null;
				}
			} // niente catch qui

		} catch (Exception e) {
			e.printStackTrace();
			// rilancio in modo tale da avvertire il chiamante
			throw new RuntimeException(e);
		}
		return result;
	}

	public int insert(Articolo articoloInput) {

		if (articoloInput.getNegozio() == null || articoloInput.getNegozio().getId() < 1)
			throw new RuntimeException("Impossibile inserire Articolo: Negozio mancante!");

		int result = 0;
		try (Connection c = MyConnection.getConnection();
				PreparedStatement ps = c
						.prepareStatement("INSERT INTO articolo (nome, matricola,negozio_id) VALUES (?, ?, ?)")) {

			ps.setString(1, articoloInput.getNome());
			ps.setString(2, articoloInput.getMatricola());
			ps.setLong(3, articoloInput.getNegozio().getId());
			result = ps.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
			// rilancio in modo tale da avvertire il chiamante
			throw new RuntimeException(e);
		}
		return result;
	}

	// TODO
	public Articolo findByIdEager(Long idInput) {
        if (idInput == null || idInput < 1)
            throw new RuntimeException("Impossibile recuperare Articolo: id mancante!");

        Articolo result = null;
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("select a.nome AS nome_A, n.nome AS nome_N, a.id AS id_A, a.negozio_id, n.id AS id_N, a.matricola AS matricola_A,  n.indirizzo AS indirizzo_N, n.dataapertura AS dataapertura_N from articolo a join negozio n on a.negozio_id = n.id where a.id = ?")) {

            ps.setLong(1, idInput);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    result = new Articolo();
                    result.setNome(rs.getString("nome_A"));
                    result.setMatricola(rs.getString("matricola_A"));
                    result.setId(rs.getLong("id_A"));

                    Negozio negozio = new Negozio();
                    negozio.setId(rs.getLong("negozio_id"));
                    negozio.setNome(rs.getString("nome_N"));
                    negozio.setIndirizzo(rs.getString("indirizzo_N"));
                    negozio.setDataApertura(
                            rs.getDate("dataapertura_N") != null ? rs.getDate("dataapertura_N").toLocalDate() : null);

                    result.setNegozio(negozio);

                } else {
                    result = null;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        return result;
	}

	public int update(Articolo articoloInput) {
        int result = 0;
        if (articoloInput.getId() == null || articoloInput.getId() < 1){ return 0;}
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("update articolo set nome= ?, matricola=?, negozio_id=? where id=?")) {

            ps.setString(1, articoloInput.getNome());
            ps.setString(2, articoloInput.getMatricola());
            ps.setLong(3, articoloInput.getNegozio().getId());
            ps.setLong(4, articoloInput.getId());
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
             PreparedStatement ps = c.prepareStatement("delete from articolo where id=?")
        ) {
            ps.setLong(1, idToDelete);
            result = ps.executeUpdate();
        }catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        return result;
	}

	public List<Articolo> findAllByNegozio(Negozio negozioInput) {
		List<Articolo> result = new ArrayList<>();
        if (negozioInput.getId() == null || negozioInput.getId() < 1){return null;}
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("select a.*, n.id AS n_id,n.nome AS n_nome,n.indirizzo AS n_indirizzo, n.dataapertura from articolo a join negozio n on a.negozio_id = n.id where a.negozio_id = ?")) {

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

                    result.add(temp);

                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        return result;
	}

	public List<Articolo> findAllByMatricola(String matricolaInput) {
        List<Articolo> result = new ArrayList<>();
        if (matricolaInput == null){return null;}
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("select a.*, n.id AS n_id,n.nome AS n_nome,n.indirizzo AS n_indirizzo, n.dataapertura from articolo a join negozio n on a.negozio_id = n.id where a.matricola = ?")) {

            ps.setString(1, matricolaInput);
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

                    result.add(temp);

                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        return result;
	}

	public List<Articolo> findAllByIndirizzoNegozio(String indirizzoNegozioInput) {
        List<Articolo> result = new ArrayList<>();
        if (indirizzoNegozioInput == null){return null;}
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("select a.*, n.id AS n_id,n.nome AS n_nome,n.indirizzo AS n_indirizzo, n.dataapertura from articolo a join negozio n on a.negozio_id = n.id where n.indirizzo = ?")) {

            ps.setString(1, indirizzoNegozioInput);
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

                    result.add(temp);

                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        return result;
	}

}
