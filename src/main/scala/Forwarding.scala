import chisel3._
import chisel3.util._
import RiscvConstants._

class Forwarding extends Module {
  val io = IO(new Bundle {
    val id_ex_rs1 = Input(UInt(5.W))
    val id_ex_rs2 = Input(UInt(5.W))
    val ex_mem_rd = Input(UInt(5.W))
    val ex_mem_reg_w = Input(Bool())
    val mem_wb_rd = Input(UInt(5.W))
    val mem_wb_reg_w = Input(Bool())
    val forward_a_sel = Output(UInt(2.W))
    val forward_b_sel = Output(UInt(2.W))
  })

  io.forward_a_sel := "b00".U(2.W)
  io.forward_b_sel := "b00".U(2.W)

  when(io.ex_mem_reg_w && io.ex_mem_rd =/= 0.U && io.ex_mem_rd === io.id_ex_rs1) {
    io.forward_a_sel := "b01".U(2.W)
  } .elsewhen(io.mem_wb_reg_w && io.mem_wb_rd =/= 0.U && io.mem_wb_rd === io.id_ex_rs1) {
    io.forward_a_sel := "b10".U(2.W)
  }

  when(io.ex_mem_reg_w && io.ex_mem_rd =/= 0.U && io.ex_mem_rd === io.id_ex_rs2) {
    io.forward_b_sel := "b01".U(2.W)
  } .elsewhen(io.mem_wb_reg_w && io.mem_wb_rd =/= 0.U && io.mem_wb_rd === io.id_ex_rs2) {
    io.forward_b_sel := "b10".U(2.W)
  }
}
