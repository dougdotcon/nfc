from .protocol import Simulator, Snapshot

if __name__ == '__main__':
    sim = Simulator()
    for marker in (None, b'DNB1', b'DNB1', b'OTHER', None):
        print(Snapshot.decode(sim.observe(marker)))
    print(Snapshot.decode(sim.observe(fault=True)))
