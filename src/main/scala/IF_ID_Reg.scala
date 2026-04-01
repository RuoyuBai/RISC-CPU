import chisel3._
import chisel3.util._
import RiscvConstants._

class IF_ID_Reg extends Module {
  val io = IO(new Bundle {
    val in_bundle = Input(new IF_ID_Bundle)
    val stall = Input(Bool())
    val flush = Input(Bool())
    val out_bundle = Output(new IF_ID_Bundle)
  })
  val NOP = "h00000013".U(32.W)

  val init_bundle = Wire(new IF_ID_Bundle())
  init_bundle.pc    := 0.U(32.W)
  init_bundle.instr := NOP

  val reg = RegInit(init_bundle)

  when(io.flush){
    reg.pc := 0.U(32.W)
    reg.instr := NOP
  } .elsewhen(io.stall){

  } .otherwise{
    reg := io.in_bundle
  }

  io.out_bundle := reg
}
