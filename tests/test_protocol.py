import unittest
from client.protocol import Snapshot, State, Simulator

class ProtocolTests(unittest.TestCase):
    def test_round_trip(self):
        for state in State:
            for seq in (0, 1, 256, 0xffffffff):
                self.assertEqual(Snapshot.decode(Snapshot(state, seq).encode()), Snapshot(state, seq))
    def test_wire_vector(self):
        self.assertEqual(Snapshot(State.MARKER, 0x12345678).encode().hex(), '0101785634120000')
    def test_invalid_size(self):
        for data in (b'', b'\x00'*7, b'\x00'*9):
            with self.assertRaises(ValueError): Snapshot.decode(data)
    def test_invalid_version(self):
        with self.assertRaises(ValueError): Snapshot.decode(bytes.fromhex('0200000000000000'))
    def test_invalid_state(self):
        with self.assertRaises(ValueError): Snapshot.decode(bytes.fromhex('0109000000000000'))
    def test_invalid_reserved(self):
        with self.assertRaises(ValueError): Snapshot.decode(bytes.fromhex('0100000000000100'))
    def test_invalid_counter(self):
        for seq in (-1, 2**32):
            with self.assertRaises(ValueError): Snapshot(State.IDLE, seq).encode()
    def test_positive_negative(self):
        sim = Simulator()
        self.assertEqual(Snapshot.decode(sim.observe(b'DNB1')), Snapshot(State.MARKER, 1))
        self.assertEqual(Snapshot.decode(sim.observe(b'DNB1')), Snapshot(State.MARKER, 1))
        self.assertEqual(Snapshot.decode(sim.observe(b'OTHER')), Snapshot(State.IDLE, 2))
    def test_fault(self):
        self.assertEqual(Snapshot.decode(Simulator().observe(fault=True)).state, State.FAULT)
    def test_wraparound(self):
        sim = Simulator(); sim.snapshot = Snapshot(State.IDLE, 0xffffffff)
        self.assertEqual(Snapshot.decode(sim.observe(b'DNB1')).sequence, 0)

if __name__ == '__main__': unittest.main()
