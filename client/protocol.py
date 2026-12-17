from dataclasses import dataclass
from enum import IntEnum
import struct

SERVICE = '7565a000-90a8-4d53-9730-6b28d7f01001'
STATUS = '7565a001-90a8-4d53-9730-6b28d7f01001'
FRAME = struct.Struct('<BBIH')

class State(IntEnum):
    IDLE = 0
    MARKER = 1
    FAULT = 2

@dataclass(frozen=True)
class Snapshot:
    state: State
    sequence: int

    def encode(self) -> bytes:
        if not isinstance(self.state, State) or not 0 <= self.sequence <= 0xffffffff:
            raise ValueError('invalid snapshot')
        return FRAME.pack(1, self.state, self.sequence, 0)

    @classmethod
    def decode(cls, data: bytes):
        if len(data) != FRAME.size:
            raise ValueError('wrong frame length')
        version, state, seq, reserved = FRAME.unpack(data)
        if version != 1 or reserved != 0:
            raise ValueError('unsupported version/reserved field')
        return cls(State(state), seq)

class Simulator:
    def __init__(self):
        self.snapshot = Snapshot(State.IDLE, 0)

    def observe(self, marker: bytes | None = None, fault: bool = False) -> bytes:
        state = State.FAULT if fault else State.MARKER if marker == b'DNB1' else State.IDLE
        old = self.snapshot
        self.snapshot = Snapshot(state, (old.sequence + (state != old.state)) & 0xffffffff)
        return self.snapshot.encode()
