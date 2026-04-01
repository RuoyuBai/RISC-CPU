import chisel3._
import chisel3.util._
import RiscvConstants._

class EX_MEM_Reg extends Module {
  val io = IO(new Bundle{
    val bundle_i = Input(new EX_MEM_Bundle)
    val bundle_o = Output(new EX_MEM_Bundle)
    val flush = Input(Bool())
  })

  val init_bundle = 0.U.asTypeOf(new EX_MEM_Bundle)
  val reg = RegInit(init_bundle)

  when(io.flush) {
    reg := init_bundle
  } .otherwise {
    reg := io.bundle_i
  }

  io.bundle_o := reg
}
