import asyncio
from .protocol import SERVICE, STATUS, Snapshot

async def main():
    from bleak import BleakScanner, BleakClient
    found = await BleakScanner.discover(timeout=5, return_adv=True)
    devices = [dev for dev, adv in found.values() if SERVICE in [s.lower() for s in adv.service_uuids]]
    if not devices:
        print('Nenhum periférico de laboratório encontrado.'); return
    for i, dev in enumerate(devices):
        print(i, dev.name, dev.address)
    choice = input('Selecione seu periférico de laboratório (Enter cancela): ').strip()
    if not choice.isdecimal() or not 0 <= int(choice) < len(devices):
        return
    async with BleakClient(devices[int(choice)], timeout=10) as client:
        while client.is_connected:
            raw = await client.read_gatt_char(STATUS)
            try:
                frame = Snapshot.decode(raw)
                print(frame.state.name, frame.sequence)
            except ValueError as e:
                print('Frame rejeitado:', e)
            await asyncio.sleep(.25)

if __name__ == '__main__':
    try:
        asyncio.run(main())
    except KeyboardInterrupt:
        pass
