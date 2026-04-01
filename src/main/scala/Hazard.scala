import chisel3._
import chisel3.util._
import RiscvConstants._

class Hazard extends Module {
  val io = IO(new Bundle {
    val id_ex_mem_r = Input(Bool())
    val id_ex_rd = Input(UInt(5.W))
    val if_id_rs1 = Input(UInt(5.W))
    val if_id_rs2 = Input(UInt(5.W))
    val stall = Output(Bool())
  })

  io.stall := false.B

  when(io.id_ex_mem_r && io.id_ex_rd =/= 0.U && (io.id_ex_rd === io.if_id_rs1 || io.id_ex_rd === io.if_id_rs2)){
    io.stall := true.B
  }
}
