package dao;

import model.Maquina;
import model.Situacao;
import model.TipoMaquina;

import java.nio.file.Path;

/** Formato da linha: tipo;codigo;modelo;ano;situacao;atributoProprio */
public class MaquinaDAO extends RepositorioArquivo<Maquina, String> {
    public MaquinaDAO() {
        this(Path.of("dados", "maquinas.txt"));
    }

    public MaquinaDAO(Path arquivo) {
        super(arquivo, "Máquina");
    }

    @Override
    protected String paraLinha(Maquina m) {
        return String.join(SEPARADOR, campo(m.getTipo()), campo(m.getCodigo()), campo(m.getModelo()),
                String.valueOf(m.getAnoFabricacao()), m.getSituacao().name(),
                String.valueOf(m.getAtributoProprio()));
    }

    @Override
    protected Maquina deLinha(String linha) {
        String[] p = separar(linha, 6);
        Maquina maquina = TipoMaquina.porNome(p[0]).criar(p[1], p[2], Integer.parseInt(p[3]), Double.parseDouble(p[5]));
        maquina.setSituacao(Situacao.valueOf(p[4]));
        return maquina;
    }

    @Override
    protected String chaveDe(Maquina m) {
        return m.getCodigo();
    }
}
