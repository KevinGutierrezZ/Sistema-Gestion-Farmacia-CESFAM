package cl.duoc.farmacia.dao;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import cl.duoc.farmacia.model.Lote;
import cl.duoc.farmacia.model.Medicamento;
import cl.duoc.farmacia.model.InsumoMedico;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FarmaciaDAOImpl implements FarmaciaDAO {

    private static final String ARCHIVO_MEDICAMENTOS = "data/medicamentos.json";
    private static final String ARCHIVO_LOTES = "data/lotes.json";
    private static final String ARCHIVO_INSUMOS = "data/insumos.json";

    private final Gson gson;

    public FarmaciaDAOImpl() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new TypeAdapter<LocalDate>() {

                    @Override
                    public void write(JsonWriter out, LocalDate fecha) throws IOException {
                        out.value(fecha.toString());
                    }

                    @Override
                    public LocalDate read(JsonReader in) throws IOException {
                        return LocalDate.parse(in.nextString());
                    }

                }.nullSafe())
                .setPrettyPrinting()
                .create();
    }

    @Override
    public List<Medicamento> cargarMedicamentos() {

        Path ruta = Path.of(ARCHIVO_MEDICAMENTOS);

        if (!Files.exists(ruta)) {
            return new ArrayList<>();
        }

        try {
            String json = Files.readString(ruta);

            Type tipoLista = new TypeToken<List<Medicamento>>() {}.getType();

            List<Medicamento> medicamentos = gson.fromJson(json, tipoLista);

            return medicamentos == null ? new ArrayList<>() : medicamentos;

        } catch (IOException e) {
            throw new RuntimeException("Error al cargar los medicamentos", e);
        }
    }

    @Override
    public void guardarMedicamentos(List<Medicamento> medicamentos) {

        Path ruta = Path.of(ARCHIVO_MEDICAMENTOS);

        try {
            Files.createDirectories(ruta.getParent());
            Files.writeString(ruta, gson.toJson(medicamentos));

        } catch (IOException e) {
            throw new RuntimeException("Error al guardar los medicamentos", e);
        }
    }

    @Override
    public List<Lote> cargarLotes() {

        Path ruta = Path.of(ARCHIVO_LOTES);

        if (!Files.exists(ruta)) {
            return new ArrayList<>();
        }

        try {
            String json = Files.readString(ruta);

            Type tipoLista = new TypeToken<List<Lote>>() {}.getType();

            List<Lote> lotes = gson.fromJson(json, tipoLista);

            return lotes == null ? new ArrayList<>() : lotes;

        } catch (IOException e) {
            throw new RuntimeException("Error al cargar los lotes", e);
        }
    }

    @Override
    public void guardarLotes(List<Lote> lotes) {

        Path ruta = Path.of(ARCHIVO_LOTES);

        try {
            Files.createDirectories(ruta.getParent());
            Files.writeString(ruta, gson.toJson(lotes));

        } catch (IOException e) {
            throw new RuntimeException("Error al guardar los lotes", e);
        }
    }

    @Override
    public List<InsumoMedico> cargarInsumos() {

        Path ruta = Path.of(ARCHIVO_INSUMOS);

        if (!Files.exists(ruta)) {
            return new ArrayList<>();
        }

        try {
            String json = Files.readString(ruta);

            Type tipoLista = new TypeToken<List<InsumoMedico>>() {}.getType();

            List<InsumoMedico> insumos = gson.fromJson(json, tipoLista);

            return insumos == null ? new ArrayList<>() : insumos;

        } catch (IOException e) {
            throw new RuntimeException("Error al cargar los insumos médicos", e);
        }
    }

    @Override
    public void guardarInsumos(List<InsumoMedico> insumos) {

        Path ruta = Path.of(ARCHIVO_INSUMOS);

        try {
            Files.createDirectories(ruta.getParent());
            Files.writeString(ruta, gson.toJson(insumos));

        } catch (IOException e) {
            throw new RuntimeException("Error al guardar los insumos médicos", e);
        }
    }
}