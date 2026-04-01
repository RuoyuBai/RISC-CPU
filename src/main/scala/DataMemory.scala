import chisel3._
import chisel3.util._
import RiscvConstants._

class DataMemory extends Module {
  val io = IO(new Bundle {
    val addr  = Input(UInt(32.W))
    val wdata = Input(UInt(32.W))
    val w_ena = Input(Bool())
    val b_ena = Input(UInt(4.W))
    val rdata = Output(UInt(32.W))
  })

  val mem = Mem(1024, Vec(4, UInt(8.W)))  //4kB
  val wordAddr = io.addr(11, 2)
  val readWord = mem(wordAddr)
  io.rdata := Cat(readWord(3), readWord(2), readWord(1), readWord(0))

  when(io.w_ena) {
    val writeWord = Wire(Vec(4, UInt(8.W)))
    writeWord(0) := io.wdata(7, 0)
    writeWord(1) := io.wdata(15, 8)
    writeWord(2) := io.wdata(23, 16)
    writeWord(3) := io.wdata(31, 24)

    for(i <- 0 until 4){
      when(io.b_ena(i)){
        mem(wordAddr)(i) := writeWord(i)
      }
    }
  }
}