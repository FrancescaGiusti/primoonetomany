package it.prova.primoonetomany.test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import it.prova.primoonetomany.dao.ArticoloDAO;
import it.prova.primoonetomany.dao.NegozioDAO;
import it.prova.primoonetomany.model.Articolo;
import it.prova.primoonetomany.model.Negozio;

public class NegozioTest {

	public static void main(String[] args) throws SQLException {
		NegozioDAO negozioDAOInstance = new NegozioDAO();
		ArticoloDAO articoloDAOInstance = new ArticoloDAO();

		// ora con i dao posso fare tutte le invocazioni che mi servono
		System.out.println("In tabella negozio ci sono " + negozioDAOInstance.list().size() + " elementi.");
		System.out.println("In tabella articolo ci sono " + articoloDAOInstance.list().size() + " elementi.");

		testInserimentoNegozio(negozioDAOInstance);
		System.out.println("In tabella negozio ci sono " + negozioDAOInstance.list().size() + " elementi.");

		testFindByIdNegozio(negozioDAOInstance);

		testInsertArticolo(negozioDAOInstance, articoloDAOInstance);
		System.out.println("In tabella negozio ci sono " + negozioDAOInstance.list().size() + " elementi.");
		System.out.println("In tabella articolo ci sono " + articoloDAOInstance.list().size() + " elementi.");

		testFindByIdArticolo(articoloDAOInstance);
		System.out.println("In tabella articolo ci sono " + articoloDAOInstance.list().size() + " elementi.");

        testUpdateNegozio(negozioDAOInstance);
        System.out.println("Nella tabella ci sono " + negozioDAOInstance.list().size() + " elementi." );

        testDeleteNegozio(negozioDAOInstance);
        System.out.println("Nella tabella ci sono " + negozioDAOInstance.list().size() + " elementi." );

        testFindAllByIniziali(negozioDAOInstance);
        System.out.println("Nella tabella ci sono " + negozioDAOInstance.list().size() + " elementi." );

        testArticoloFindByIdEager(articoloDAOInstance);
        System.out.println("Nella tabella ci sono " + articoloDAOInstance.list().size() + " elementi." );

        testUpdateArticolo(articoloDAOInstance);
        System.out.println("Nella tabella ci sono " + articoloDAOInstance.list().size() + " elementi." );

        testDeleteArticolo(articoloDAOInstance);
        System.out.println("Nella tabella ci sono " + articoloDAOInstance.list().size() + " elementi." );

        testFindAllByNegozio(negozioDAOInstance,articoloDAOInstance);
        System.out.println("In tabella articolo ci sono " + articoloDAOInstance.list().size() + " elementi.");

        testFindAllByMatricola(articoloDAOInstance);
        System.out.println("In tabella articolo ci sono " + articoloDAOInstance.list().size() + " elementi.");

        testFindAllByIndirizzoNegozio(negozioDAOInstance,articoloDAOInstance);
        System.out.println("In tabella articolo ci sono " + articoloDAOInstance.list().size() + " elementi.");

        testPopulateArticoli(negozioDAOInstance);
        System.out.println("In tabella articolo ci sono " + articoloDAOInstance.list().size() + " elementi.");





		// ESERCIZIO: COMPLETARE DAO E TEST RELATIVI

		// ESERCIZIO SUCCESSIVO
		/*
		 * se io voglio caricare un negozio e contestualmente anche i suoi articoli
		 * dovrò sfruttare il populateArticoli presente dentro negoziodao. Per esempio
		 * Negozio negozioCaricatoDalDb = negozioDAOInstance.selectById...
		 * 
		 * negozioDAOInstance.populateArticoli(negozioCaricatoDalDb);
		 * 
		 * e da qui in poi il negozioCaricatoDalDb.getArticoli() non deve essere più a
		 * size=0 (se ha articoli ovviamente) LAZY FETCHING (poi ve lo spiego)
		 */

	}

	private static void testInserimentoNegozio(NegozioDAO negozioDAOInstance) {
		System.out.println(".......testInserimentoNegozio inizio.............");
		int quantiNegoziInseriti = negozioDAOInstance
				.insert(new Negozio("Negozio1", "via dei mille 14", LocalDate.parse("2019-03-29")));
		if (quantiNegoziInseriti < 1)
			throw new RuntimeException("testInserimentoNegozio : FAILED");

		System.out.println(".......testInserimentoNegozio fine: PASSED.............");
	}

	private static void testFindByIdNegozio(NegozioDAO negozioDAOInstance) {
		System.out.println(".......testFindByIdNegozio inizio.............");
		List<Negozio> elencoNegoziPresenti = negozioDAOInstance.list();
		if (elencoNegoziPresenti.isEmpty())
			throw new RuntimeException("testFindByIdNegozio : FAILED, non ci sono negozi sul DB");

		Negozio primoNegozioDellaLista = elencoNegoziPresenti.get(0);

		Negozio negozioCheRicercoColDAO = negozioDAOInstance.findById(primoNegozioDellaLista.getId());
		if (negozioCheRicercoColDAO == null
				|| !negozioCheRicercoColDAO.getNome().equals(primoNegozioDellaLista.getNome()))
			throw new RuntimeException("testFindByIdNegozio : FAILED, i nomi non corrispondono");

		System.out.println(".......testFindByIdNegozio fine: PASSED.............");
	}

	private static void testInsertArticolo(NegozioDAO negozioDAOInstance, ArticoloDAO articoloDAOInstance) {
		System.out.println(".......testInsertArticolo inizio.............");
		// mi serve un negozio esistente
		List<Negozio> elencoNegoziPresenti = negozioDAOInstance.list();
		if (elencoNegoziPresenti.isEmpty())
			throw new RuntimeException("testInsertArticolo : FAILED, non ci sono negozi sul DB");

		Negozio primoNegozioDellaLista = elencoNegoziPresenti.get(0);

		int quantiArticoliInseriti = articoloDAOInstance
				.insert(new Articolo("articolo1", "matricola1", primoNegozioDellaLista));
		if (quantiArticoliInseriti < 1)
			throw new RuntimeException("testInsertArticolo : FAILED");

		System.out.println(".......testInsertArticolo fine: PASSED.............");
	}

	private static void testFindByIdArticolo(ArticoloDAO articoloDAOInstance) {
		System.out.println(".......testFindByIdArticolo inizio.............");
		List<Articolo> elencoArticoliPresenti = articoloDAOInstance.list();
		if (elencoArticoliPresenti.isEmpty())
			throw new RuntimeException("testFindByIdArticolo : FAILED, non ci sono articoli sul DB");

		Articolo primoArticoloDellaLista = elencoArticoliPresenti.get(0);

		Articolo articoloCheRicercoColDAO = articoloDAOInstance.findById(primoArticoloDellaLista.getId());
		if (articoloCheRicercoColDAO == null
				|| !articoloCheRicercoColDAO.getNome().equals(primoArticoloDellaLista.getNome()))
			throw new RuntimeException("testFindByIdArticolo : FAILED, i nomi non corrispondono");

		System.out.println(".......testFindByIdArticolo fine: PASSED.............");
	}

    private static void testUpdateNegozio(NegozioDAO negozioDaoInstance) throws SQLException {
        System.out.println(".......testUpdateNegozio inizio.............");
        List<Negozio> negoziPresenti = negozioDaoInstance.list();

        if (!negoziPresenti.isEmpty()) {
            Negozio elementoCheVoglioModificare = negoziPresenti.get(0);
            String nuovoValoreDaAssegnareANegozio = "Via Cinema 4";
            System.out.println("...before update: " + elementoCheVoglioModificare);
            elementoCheVoglioModificare.setIndirizzo(nuovoValoreDaAssegnareANegozio);
            negozioDaoInstance.update(elementoCheVoglioModificare);

            Long idElementoRicaricataDaDbPerTestUpdate = elementoCheVoglioModificare.getId();
            Negozio elementoRicaricataDaDbPerTestUpdate = negozioDaoInstance
                    .findById(idElementoRicaricataDaDbPerTestUpdate);
            System.out.println("...after update: " + elementoRicaricataDaDbPerTestUpdate);
            System.out.println("carico negozio con id: " + idElementoRicaricataDaDbPerTestUpdate);
            if (elementoRicaricataDaDbPerTestUpdate == null
                    || !elementoRicaricataDaDbPerTestUpdate.getIndirizzo().equals(nuovoValoreDaAssegnareANegozio))
                throw new AssertionError("se ne esiste almeno uno: FAILED");
        }
        System.out.println(".......testUpdateNegozio fine: PASSED.............");

    }

    private static void testDeleteNegozio(NegozioDAO negozioDaoInstance){
        System.out.println(".......testDeleteNegozio inizio.............");
        List<Negozio> negoziPresenti = negozioDaoInstance.list();

        if (!negoziPresenti.isEmpty()) {
            Negozio elementoCheVoglioEliminare = negoziPresenti.get(0);
            Long idElementoRicaricataDaDbPerTestDelete = elementoCheVoglioEliminare.getId();

            negozioDaoInstance.delete(idElementoRicaricataDaDbPerTestDelete);

            Negozio elementoRicaricatoDaDbPerTestUpdate = negozioDaoInstance
                    .findById(idElementoRicaricataDaDbPerTestDelete);
            if (elementoRicaricatoDaDbPerTestUpdate != null)
                throw new AssertionError("test di rimozione: FAILED");
        } else
            throw new AssertionError("test di rimozione: FAILED in quanto non c'è nulla da rimuovere");
        System.out.println(".......testDeleteNegozio fine: PASSED.............");
    }

    private static void testFindAllByIniziali(NegozioDAO negozioDaoInstance){
        System.out.println(".......testFindAllByIniziali inizio.............");
        List<Negozio> elencoNegoziPresenti = negozioDaoInstance.list();
        if (elencoNegoziPresenti.isEmpty())
            throw new RuntimeException("testFindAllByIniziali : FAILED, non ci sono negozi sul DB");
        Negozio primoNegozioLista = elencoNegoziPresenti.get(0);
        String iniziale = primoNegozioLista.getNome().substring(0,1);
        List<Negozio> negoziCheRicercoColDAO = negozioDaoInstance.findAllByIniziali(iniziale);
        if (negoziCheRicercoColDAO == null)
            throw new RuntimeException("testFindAllByIniziali : FAILED, l'iniziale non corrisponde");

        System.out.println(".......testFindAllByIniziali fine: PASSED.............");
    }

    private static void testArticoloFindByIdEager(ArticoloDAO articoloDAOInstance){
        System.out.println(".......testArticoloFindByIdEager inizio.............");
        List<Articolo> elencoArticoliPresenti = articoloDAOInstance.list();
        if (elencoArticoliPresenti.isEmpty())
            throw new RuntimeException("testArticoloFindByIdEager : FAILED, non ci sono articoli sul DB");

        Articolo primoArticoloDellaLista = elencoArticoliPresenti.get(0);

        Articolo articoloCheRicercoColDAO = articoloDAOInstance.findByIdEager(primoArticoloDellaLista.getId());

        if (articoloCheRicercoColDAO == null
                || !articoloCheRicercoColDAO.getNome().equals(primoArticoloDellaLista.getNome()))
            throw new RuntimeException("testArticoloFindByIdEager : FAILED, i nomi non corrispondono");

        System.out.println(".......testArticoloFindByIdEager fine: PASSED.............");
    }

    private static void testUpdateArticolo(ArticoloDAO articoloDAOInstance) throws SQLException {
        System.out.println(".......testUpdateArticolo inizio.............");
        List<Articolo> articoliPresenti = articoloDAOInstance.list();

        if (!articoliPresenti.isEmpty()) {
            Articolo elementoCheVoglioModificare = articoliPresenti.get(0);
            String nuovoValoreDaAssegnareANegozio = "calzini";
            System.out.println("...before update: " + elementoCheVoglioModificare);
            elementoCheVoglioModificare.setNome(nuovoValoreDaAssegnareANegozio);
            articoloDAOInstance.update(elementoCheVoglioModificare);

            Long idElementoRicaricataDaDbPerTestUpdate = elementoCheVoglioModificare.getId();
            Articolo elementoRicaricataDaDbPerTestUpdate = articoloDAOInstance
                    .findByIdEager(idElementoRicaricataDaDbPerTestUpdate);
            System.out.println("...after update: " + elementoRicaricataDaDbPerTestUpdate);
            System.out.println("carico articolo con id: " + idElementoRicaricataDaDbPerTestUpdate);
            if (elementoRicaricataDaDbPerTestUpdate == null
                    || !elementoRicaricataDaDbPerTestUpdate.getNome().equals(nuovoValoreDaAssegnareANegozio))
                throw new AssertionError("se ne esiste almeno uno: FAILED");
        }
        System.out.println(".......testUpdateArticolo fine: PASSED.............");

    }

    private static void testDeleteArticolo(ArticoloDAO articoloDAOInstance){
        System.out.println(".......testDeleteArticolo inizio.............");
        List<Articolo> articoliPresenti = articoloDAOInstance.list();

        if (!articoliPresenti.isEmpty()) {
            Articolo elementoCheVoglioEliminare = articoliPresenti.get(0);
            Long idElementoRicaricataDaDbPerTestDelete = elementoCheVoglioEliminare.getId();

            articoloDAOInstance.delete(idElementoRicaricataDaDbPerTestDelete);

            Articolo elementoRicaricatoDaDbPerTestUpdate = articoloDAOInstance
                    .findById(idElementoRicaricataDaDbPerTestDelete);
            if (elementoRicaricatoDaDbPerTestUpdate != null)
                throw new AssertionError("test di rimozione: FAILED");
        } else
            throw new AssertionError("test di rimozione: FAILED in quanto non c'è nulla da rimuovere");
        System.out.println(".......testDeleteArticolo fine: PASSED.............");
    }

    private static void testFindAllByNegozio(NegozioDAO negozioDAOInstance, ArticoloDAO articoloDAOInstance) {
        System.out.println(".......testFindAllByNegozio inizio.............");
        List<Negozio> elencoNegoziPresenti = negozioDAOInstance.list();
        if (elencoNegoziPresenti.isEmpty())
            throw new RuntimeException("testFindAllByNegozio : FAILED, non ci sono negozi sul DB");

        Negozio primoNegozioDellaLista = elencoNegoziPresenti.get(0);

        List<Articolo> articoliCheRicercoColDAO = articoloDAOInstance.findAllByNegozio(primoNegozioDellaLista);
        System.out.println(".......testFindAllByNegozio fine: PASSED.............");
    }

    private static void testFindAllByMatricola(ArticoloDAO articoloDAOInstance) {
        System.out.println(".......testFindAllByMatricola inizio.............");
        List<Articolo> elencoArticoliPresenti = articoloDAOInstance.list();
        if (elencoArticoliPresenti.isEmpty())
            throw new RuntimeException("testFindAllByMatricola : FAILED, non ci sono articoli sul DB");

        Articolo primoArticoloDellaLista = elencoArticoliPresenti.get(0);

        List<Articolo> articoliCheRicercoColDAO = articoloDAOInstance.findAllByMatricola(primoArticoloDellaLista.getMatricola());
        System.out.println(".......testFindAllByMatricola fine: PASSED.............");
    }

    private static void testFindAllByIndirizzoNegozio(NegozioDAO negozioDAOInstance, ArticoloDAO articoloDAOInstance) {
        System.out.println(".......testFindAllByIndirizzoNegozio inizio.............");
        List<Negozio> elencoNegoziPresenti = negozioDAOInstance.list();
        if (elencoNegoziPresenti.isEmpty())
            throw new RuntimeException("testFindAllByIndirizzoNegozio : FAILED, non ci sono negozi sul DB");

        Negozio primoNegozioDellaLista = elencoNegoziPresenti.get(0);

        List<Articolo> articoliCheRicercoColDAO = articoloDAOInstance.findAllByIndirizzoNegozio(primoNegozioDellaLista.getIndirizzo());
        System.out.println(".......testFindAllByIndirizzoNegozio fine: PASSED.............");
    }

    private static void testPopulateArticoli(NegozioDAO negozioDAOInstance) throws SQLException {
        System.out.println(".......testPopulateArticoli inizio.............");
        List<Negozio> elencoNegoziPresenti = negozioDAOInstance.list();
        if (elencoNegoziPresenti.isEmpty())
            throw new RuntimeException("testPopulateArticoli : FAILED, non ci sono negozi sul DB");

        Negozio primoNegozioDellaLista = elencoNegoziPresenti.get(0);

        negozioDAOInstance.populateArticoli(primoNegozioDellaLista);
        System.out.println(".......testPopulateArticoli fine: PASSED.............");
    }

}
