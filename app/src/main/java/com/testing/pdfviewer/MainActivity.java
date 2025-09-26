/*
package com.testing.pdfviewer;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import com.github.barteksc.pdfviewer.PDFView;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import android.Manifest;

public class MainActivity extends AppCompatActivity {

    private PDFView pdfView;
    private OverlayView overlayView;
    private TextView txtResultados;
    private EditText editSearch;
    private File pdfFile;
    private static final int REQUEST_CODE_STORAGE = 100;
    private static final int REQUEST_CODE_ALL_FILES = 101;

    private Button btnSearch, btnPrev, btnNext;
    private List<TextHighlightStripper.HighlightInfo> highlights = new ArrayList<>();
    private List<Integer> paginasEncontradas = new ArrayList<>();
    private List<HighlightMatch> matches = new ArrayList<>();
    private int indiceActual = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        verificarPermisos();
        overlayView = findViewById(R.id.overlayView);
        pdfView = findViewById(R.id.pdfView);
        editSearch = findViewById(R.id.editSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);
        txtResultados = findViewById(R.id.txtResultados);
        overlayView.setPDFView(pdfView);

        // Inicializar PDFBox
        PDFBoxResourceLoader.init(getApplicationContext());

        // Ruta del PDF (ejemplo en carpeta Download)
        pdfFile = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS), "ejemplo.pdf");

        if (pdfFile.exists()) {
            cargarPDF(pdfFile);
        } else {
            Toast.makeText(this, "PDF no encontrado en Downloads", Toast.LENGTH_LONG).show();
        }

        // Acción de búsqueda
        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String palabra = editSearch.getText().toString().trim();
                if (!palabra.isEmpty()) {
                    buscarPalabraEnPDF(palabra);
                } else {
                    Toast.makeText(MainActivity.this, "Ingrese una palabra", Toast.LENGTH_SHORT).show();
                }
            }
        });
        btnPrev.setOnClickListener(v -> moverCoincidencia(-1));
        btnNext.setOnClickListener(v -> moverCoincidencia(1));
    }

    private void cargarPDF(File file) {
        pdfView.fromFile(file)
                .enableSwipe(true)
                .swipeHorizontal(false)
                .enableDoubletap(true)
                .defaultPage(0)
                .spacing(10)
                .load();
    }
    private void buscarPalabraEnPDF(String palabraClave) {
        matches.clear();
        paginasEncontradas.clear();
        indiceActual = -1;

        try {
            PDDocument document = PDDocument.load(pdfFile);

            WordPositionStripper stripper = new WordPositionStripper(palabraClave);
            stripper.setStartPage(1);
            stripper.setEndPage(document.getNumberOfPages());
            stripper.getText(document);

            matches.addAll(stripper.getMatches());

            // Crear lista de páginas únicas para navegar
            for (HighlightMatch m : matches) {
                if (!paginasEncontradas.contains(m.pageIndex)) {
                    paginasEncontradas.add(m.pageIndex);
                }
            }

            document.close();

            if (matches.isEmpty()) {
                txtResultados.setText("0 coincidencias");
                Toast.makeText(this, "No se encontró la palabra", Toast.LENGTH_SHORT).show();
            } else {
                txtResultados.setText(matches.size() + " coincidencias");
                indiceActual = 0;
                irAPagina(matches.get(indiceActual).pageIndex);
            }

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al leer PDF", Toast.LENGTH_SHORT).show();
        }
    }

    private void buscarPalabraEnPDF_old(String palabraClave) {
        try {
            PDDocument document = PDDocument.load(pdfFile);
            PDFTextStripper stripper = new PDFTextStripper();
            int totalPages = document.getNumberOfPages();

            paginasEncontradas.clear(); // limpiar resultados previos
            indiceActual = -1;

            int totalCoincidencias = 0;

            for (int i = 1; i <= totalPages; i++) {
                stripper.setStartPage(i);
                stripper.setEndPage(i);
                String text = stripper.getText(document);

                // Contar todas las coincidencias en la página actual
                int index = 0;
                while ((index = text.toLowerCase().indexOf(palabraClave.toLowerCase(), index)) != -1) {
                    totalCoincidencias++;
                    paginasEncontradas.add(i); // sigue guardando la página para poder navegar
                    index += palabraClave.length();
                }
            }

            document.close();

            if (totalCoincidencias == 0) {
                txtResultados.setText("0 coincidencias");
                Toast.makeText(this, "No se encontró la palabra", Toast.LENGTH_SHORT).show();
            } else {
                txtResultados.setText(totalCoincidencias + " coincidencias");
                indiceActual = 0;
                irAPagina(paginasEncontradas.get(indiceActual));
            }

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al leer PDF", Toast.LENGTH_SHORT).show();
        }
    }

    private void verificarPermisos() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11 o superior
            if (!Environment.isExternalStorageManager()) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, REQUEST_CODE_ALL_FILES);
            }
        } else {
            // Android 10 o menor
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        REQUEST_CODE_STORAGE);
            }
        }
    }
    private void moverCoincidencia(int direccion) {
        if (matches.isEmpty()) return;

        indiceActual += direccion;
        if (indiceActual < 0) indiceActual = matches.size() - 1;
        if (indiceActual >= matches.size()) indiceActual = 0;

        HighlightMatch m = matches.get(indiceActual);
        irAPagina(m.pageIndex);
    }

    private void moverCoincidencia_old(int direccion) {
        if (paginasEncontradas.isEmpty()) return;

        indiceActual += direccion;

        if (indiceActual < 0) indiceActual = paginasEncontradas.size() - 1;
        if (indiceActual >= paginasEncontradas.size()) indiceActual = 0;

        irAPagina(paginasEncontradas.get(indiceActual));
    }

    private void irAPagina(int page) {
        pdfView.jumpTo(page - 1, true);
        overlayView.setMatches(matches);
        overlayView.setCurrentPage(page);
        overlayView.setCurrentIndex(indiceActual);
        txtResultados.setText((indiceActual + 1) + " / " + matches.size() + " coincidencias");
    }
    private void irAPagina_old(int pagina) {
        pdfView.jumpTo(pagina - 1, true);
        //overlayView.setHighlights(highlights, pagina);
        txtResultados.setText(
                (indiceActual + 1) + " / " + paginasEncontradas.size() + " coincidencias"
        );
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CODE_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permisos concedidos", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permisos denegados", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
*/
package com.testing.pdfviewer;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.Manifest;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.sidesheet.SideSheetBehavior;
import com.google.android.material.sidesheet.SideSheetCallback;

import app.opendocument.android.pdf2htmlex.pdf2htmlEX;
import java.io.File;
import java.io.InputStream;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "PDFViewer";
    private WebView webView;
    private EditText searchText;
    private Button btnSearch,btnNext, btnPrev, btnClear;;
    private String htmlPath;
    File htmlFile;
    private FrameLayout sideSheet;
    private BottomSheetBehavior<View> sideBehavior;
    private FloatingActionButton fab;
    private static final int REQUEST_CODE_STORAGE = 100;
    private static final int REQUEST_CODE_ALL_FILES = 101;
    private TextView tvResultCount;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        verificarPermisos();
        webView = findViewById(R.id.webView);
        searchText = findViewById(R.id.searchText);
        btnSearch = findViewById(R.id.btnSearch);
        btnNext = findViewById(R.id.btnNext);
        btnPrev = findViewById(R.id.btnPrev);
        btnClear = findViewById(R.id.btnClear);
        webView.getSettings().setJavaScriptEnabled(true);
        tvResultCount = findViewById(R.id.tvResultCount);
        // 1️⃣ Convertir PDF a HTML
        convertPdfToHtml("ejemplo.pdf");

        WebSettings settings = webView.getSettings();

// ✅ Habilitar zoom con gestos
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false); // oculta los botones de zoom en pantalla

// ✅ Ajustar el contenido al ancho de la pantalla
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        // Side sheet
        sideSheet = findViewById(R.id.standard_side_sheet);
        sideBehavior = BottomSheetBehavior.from(sideSheet);
        sideBehavior.setDraggable(true);
        sideBehavior.setState(BottomSheetBehavior.STATE_HIDDEN); // oculto al inicio

        fab = findViewById(R.id.fabSearch);
        fab.setOnClickListener(v -> toggleSideSheet());

        // Optional: callback para animar FAB o actualizar UI según estado
        sideBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View sideSheet, int newState) {
                // ejemplo: rotar FAB cuando se abre
                if (newState == SideSheetBehavior.STATE_EXPANDED) fab.setRotation(45f);
                else fab.setRotation(0f);
            }
            @Override
            public void onSlide(@NonNull View sideSheet, float slideOffset) { /* opcional */ }
        });
        //assertTrue("Converted HTML file not found! " + pdfFile.getName(), htmlFile.exists());
        //assertTrue("Converted HTML file empty! " + pdfFile.getName(), htmlFile.length() > 0);
        // 2️⃣ Cargar HTML en WebView
        Log.d(TAG, "Iniciando WebView...");
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", htmlFile);
        Log.d(TAG, "URI: " + uri.toString());
        webView.loadUrl(uri.toString());
        //webView.loadUrl("file://" + htmlPath);

// 3️⃣ Botón de búsqueda

        // Buscar
        btnSearch.setOnClickListener(v -> {
            String text = searchText.getText().toString();
            if (!text.isEmpty()) {
                webView.findAllAsync(text);
                webView.findNext(true);
                actualizarContador(text);
            }
        });
        // Siguiente coincidencia
        btnNext.setOnClickListener(v -> webView.findNext(true));

        // Anterior coincidencia
        btnPrev.setOnClickListener(v -> webView.findNext(false));

        // Limpiar resaltado
        btnClear.setOnClickListener(v -> {
            webView.clearMatches();
            tvResultCount.setText("0 resultados");
        });
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void buscarEnWebView(String texto) {
        webView.getSettings().setJavaScriptEnabled(true);

        // Habilita el buscador de WebView
        webView.findAllAsync(texto);

        // Opcional: mueve el foco al primer resultado
        webView.findNext(true);
    }

    // 🔍 Contador de coincidencias
    private void actualizarContador(String query) {
        webView.setFindListener((activeMatchOrdinal, numberOfMatches, isDoneCounting) -> {
            if (isDoneCounting) {
                if (numberOfMatches > 0) {
                    tvResultCount.setText((activeMatchOrdinal + 1) + " / " + numberOfMatches + " resultados");
                } else {
                    tvResultCount.setText("0 resultados");
                }
            }
        });
        webView.findAllAsync(query);
    }
    private void convertPdfToHtml(String pdfFileName) {
        Log.d(TAG, "convertPdfToHtml() called with: pdfFileName = [" + pdfFileName + "]");
        try {

            htmlFile = convertPdfToHtml(this, pdfFileName);
            Log.d(TAG, "Output HTML: " + htmlFile.getAbsolutePath());
            //Pdf2HtmlEX.convert(pdfStream, htmlFile.getAbsolutePath());
            htmlPath = htmlFile.getAbsolutePath();
        } catch (Exception e) {
            Log.e(TAG, "1 Error al convertir PDF a HTML", e);
        }
    }
    public File convertPdfToHtml(Context context, String pdfFileName) {
        try {
            File inputPdf = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS), "ejemplo.pdf");
            Log.d(TAG, "Input PDF: " + inputPdf.getAbsolutePath());
            File outputHtml = new pdf2htmlEX(context)
                    .setInputPDF(inputPdf)
                    .convert();
            return outputHtml;
        } catch (Exception e) {
            Log.e(TAG, "2 Error al convertir PDF a HTML", e);
            return null;
        }
    }
    private void searchInHtml(String text) {
        String js = "javascript:(function() {" +
                "var bodyText = document.body.innerHTML;" +
                "var regex = new RegExp('" + text + "', 'gi');" +
                "document.body.innerHTML = bodyText.replace(regex, '<span style=\"background-color: yellow;\">$&</span>');" +
                "})()";
        webView.evaluateJavascript(js, null);
    }
    private void searchInHtml_new(String text) {
        String js =
                "javascript:(function() {" +
                        "  function highlight(term) {" +
                        "    if (!term) return;" +
                        "    var walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT, null, false);" +
                        "    while(walker.nextNode()) {" +
                        "      var node = walker.currentNode;" +
                        "      var regex = new RegExp(term, 'gi');" +
                        "      if (regex.test(node.nodeValue)) {" +
                        "        var span = document.createElement('span');" +
                        "        span.style.backgroundColor = 'yellow';" +
                        "        span.textContent = node.nodeValue;" +
                        "        node.parentNode.replaceChild(span, node);" +
                        "      }" +
                        "    }" +
                        "  }" +
                        "  highlight('" + text + "');" +
                        "})()";
        webView.evaluateJavascript(js, null);
    }

    private void verificarPermisos() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11 o superior
            if (!Environment.isExternalStorageManager()) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, REQUEST_CODE_ALL_FILES);
            }
        } else {
            // Android 10 o menor
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        REQUEST_CODE_STORAGE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CODE_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permisos concedidos", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permisos denegados", Toast.LENGTH_SHORT).show();
            }
        }
    }
    private void toggleSideSheet() {
        if (sideBehavior.getState() == BottomSheetBehavior.STATE_HIDDEN) {
            //expand
            sideBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        } else {
            sideBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);   // oculta
        }
    }

    @Override
    public void onBackPressed() {
        if (sideBehavior != null && sideBehavior.getState() == BottomSheetBehavior.STATE_EXPANDED) {
            sideBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);   // oculta
        } else {
            super.onBackPressed();
        }
    }
}
