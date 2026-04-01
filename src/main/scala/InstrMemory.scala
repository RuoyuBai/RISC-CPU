import chisel3._
import chisel3.util._
import RiscvConstants._

class InstrMemory extends Module {
  val io = IO(new Bundle {
    val addr = Input(UInt(32.W))
    val data = Output(UInt(32.W))
  })
  val mem = Mem(1024,UInt(32.W))
  val word_addr = io.addr(11,2)
  io.data := mem(word_addr)
}
