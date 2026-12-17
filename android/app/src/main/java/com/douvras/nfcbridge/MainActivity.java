package com.douvras.nfcbridge;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.*;
import android.bluetooth.le.*;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelUuid;
import android.widget.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;

public class MainActivity extends Activity {
    private static final UUID SERVICE = UUID.fromString("7565a000-90a8-4d53-9730-6b28d7f01001");
    private static final UUID STATUS = UUID.fromString("7565a001-90a8-4d53-9730-6b28d7f01001");
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<String,BluetoothDevice> found = new LinkedHashMap<>();
    private BluetoothLeScanner scanner;
    private BluetoothGatt gatt;
    private BluetoothGattCharacteristic characteristic;
    private boolean scanning, busy;
    private TextView status;
    private Button scan, read;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL); layout.setPadding(32,48,32,32);
        TextView title = new TextView(this); title.setText("Douvras NFC Bridge"); title.setTextSize(26); layout.addView(title);
        TextView detail = new TextView(this); detail.setText("Laboratório • etiqueta DNB1 • sem pagamentos\nSelecione apenas seu próprio periférico."); layout.addView(detail);
        status = new TextView(this); status.setText("Desconectado"); status.setTextSize(20); layout.addView(status);
        scan = new Button(this); scan.setText("Buscar adaptador"); scan.setOnClickListener(v -> startScan()); layout.addView(scan);
        read = new Button(this); read.setText("Consultar estado"); read.setEnabled(false); read.setOnClickListener(v -> requestRead()); layout.addView(read);
        Button disconnect = new Button(this); disconnect.setText("Desconectar"); disconnect.setOnClickListener(v -> close()); layout.addView(disconnect);
        setContentView(layout);
    }
    private boolean permitted() {
        return checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
    }
    private void startScan() {
        if (!permitted()) { requestPermissions(new String[]{Manifest.permission.BLUETOOTH_SCAN,Manifest.permission.BLUETOOTH_CONNECT}, 10); return; }
        close();
        BluetoothManager manager = getSystemService(BluetoothManager.class);
        BluetoothAdapter adapter = manager == null ? null : manager.getAdapter();
        if (adapter == null || !adapter.isEnabled()) { status.setText("Ative o Bluetooth"); return; }
        scanner = adapter.getBluetoothLeScanner();
        if (scanner == null) { status.setText("BLE indisponível"); return; }
        found.clear(); scanning = true; scan.setEnabled(false); status.setText("Buscando por 5 segundos…");
        try {
            scanner.startScan(Collections.singletonList(new ScanFilter.Builder().setServiceUuid(new ParcelUuid(SERVICE)).build()), new ScanSettings.Builder().build(), scanCallback);
            handler.postDelayed(this::finishScan,5000);
        } catch (RuntimeException ex) { close(); status.setText("Falha na busca"); }
    }
    private final ScanCallback scanCallback = new ScanCallback() {
        @Override public void onScanResult(int type, ScanResult result) { runOnUiThread(() -> { if (scanning) found.put(result.getDevice().getAddress(),result.getDevice()); }); }
        @Override public void onScanFailed(int code) { runOnUiThread(() -> { close(); status.setText("Busca falhou: " + code); }); }
    };
    private void stopScan() {
        if (scanning && scanner != null && permitted()) { try { scanner.stopScan(scanCallback); } catch (RuntimeException ignored) {} }
        scanning = false; scan.setEnabled(true);
    }
    private void finishScan() {
        if (!scanning) return;
        stopScan();
        if (found.isEmpty()) { status.setText("Nenhum adaptador encontrado"); return; }
        List<BluetoothDevice> devices = new ArrayList<>(found.values());
        String[] labels = new String[devices.size()];
        for (int i=0;i<labels.length;i++) labels[i] = devices.get(i).getAddress();
        status.setText("Escolha seu adaptador");
        new AlertDialog.Builder(this).setTitle("Periférico de laboratório").setItems(labels,(d,i)->connect(devices.get(i))).setNegativeButton("Cancelar",null).show();
    }
    private void connect(BluetoothDevice device) {
        if (!permitted()) return;
        close(); status.setText("Conectando…");
        try { gatt = device.connectGatt(this,false,callback,BluetoothDevice.TRANSPORT_LE); }
        catch (RuntimeException ex) { close(); status.setText("Falha de conexão"); }
        BluetoothGatt connecting = gatt;
        handler.postDelayed(() -> { if (connecting != null && gatt == connecting && characteristic == null) { close(); status.setText("Tempo de conexão excedido"); } },15000);
    }
    private final BluetoothGattCallback callback = new BluetoothGattCallback() {
        @Override public void onConnectionStateChange(BluetoothGatt g,int result,int state) { runOnUiThread(() -> {
            if (g != gatt) return;
            if (result == BluetoothGatt.GATT_SUCCESS && state == BluetoothProfile.STATE_CONNECTED && permitted()) {
                if (!g.discoverServices()) { close(); status.setText("Falha ao descobrir serviços"); }
            } else if (state == BluetoothProfile.STATE_DISCONNECTED || result != BluetoothGatt.GATT_SUCCESS) { close(); status.setText("Desconectado"); }
        }); }
        @Override public void onServicesDiscovered(BluetoothGatt g,int result) { runOnUiThread(() -> {
            if (g != gatt) return;
            BluetoothGattService service = g.getService(SERVICE);
            characteristic = result == BluetoothGatt.GATT_SUCCESS && service != null ? service.getCharacteristic(STATUS) : null;
            if (characteristic == null) { close(); status.setText("Serviço incompatível"); return; }
            status.setText("Conectado • consulte o estado"); read.setEnabled(true);
        }); }
        @Override public void onCharacteristicRead(BluetoothGatt g,BluetoothGattCharacteristic c,byte[] value,int result) { render(g,value,result); }
        @SuppressWarnings("deprecation") @Override public void onCharacteristicRead(BluetoothGatt g,BluetoothGattCharacteristic c,int result) { if (android.os.Build.VERSION.SDK_INT < 33) render(g,c.getValue(),result); }
    };
    private void requestRead() {
        if (busy || gatt == null || characteristic == null || !permitted()) return;
        busy = true; read.setEnabled(false);
        if (!gatt.readCharacteristic(characteristic)) { busy = false; read.setEnabled(true); status.setText("Consulta não iniciada"); return; }
        BluetoothGatt active = gatt;
        handler.postDelayed(() -> { if (gatt == active && busy) { close(); status.setText("Consulta expirou; reconecte"); } },5000);
    }
    private void render(BluetoothGatt source, byte[] data,int result) { runOnUiThread(() -> {
        if (gatt != source) return;
        busy = false; read.setEnabled(true);
        if (result != BluetoothGatt.GATT_SUCCESS || data == null || data.length != 8 || data[0] != 1 || data[1] < 0 || data[1] > 2 || data[6] != 0 || data[7] != 0) { status.setText("Resposta inválida"); return; }
        long counter = Integer.toUnsignedLong(ByteBuffer.wrap(data,2,4).order(ByteOrder.LITTLE_ENDIAN).getInt());
        String[] states = {"Sem marcador", "Marcador de teste presente", "Falha do controlador"};
        status.setText(states[data[1]] + "\nSequência: " + counter);
    }); }
    private void close() {
        handler.removeCallbacksAndMessages(null); stopScan();
        BluetoothGatt old = gatt; gatt = null; characteristic = null; busy = false;
        if (old != null && permitted()) { try { old.disconnect(); old.close(); } catch (RuntimeException ignored) {} }
        read.setEnabled(false); status.setText("Desconectado");
    }
    @Override protected void onStop() { super.onStop(); close(); }
}
