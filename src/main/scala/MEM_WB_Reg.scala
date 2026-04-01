import chisel3._
import chisel3.util._
import RiscvConstants._

class MEM_WB_Reg extends Module {
  val io = IO(new Bundle {
    val bundle_i = Input(new MEM_WB_Bundle)
    val stall = Input(Bool())
    val flush = Input(Bool())
    val bundle_o = Output(new MEM_WB_Bundle)
  })

  val init_bundle = 0.U.asTypeOf(new MEM_WB_Bundle())
  val reg = RegInit(init_bundle)

  when(io.flush) {
    reg := init_bundle
  } .elsewhen(io.stall) {

  } .otherwise {
    reg := io.bundle_i
  }

  io.bundle_o := reg
}
