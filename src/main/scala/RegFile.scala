import chisel3._
import chisel3.util._
import RiscvConstants._

class RegFile extends Module {
  val io = IO(new Bundle{
    val rs1_addr = Input(UInt(5.W))
    val rs2_addr = Input(UInt(5.W))
    val rd_addr = Input(UInt(5.W))
    val rd_data = Input(UInt(32.W))
    val rd_w_ena = Input(Bool())
    val rs1_data = Output(UInt(32.W))
    val rs2_data = Output(UInt(32.W))
  })
  val regs = Mem(32,UInt(32.W))
  val rs1_x0 = io.rs1_addr === 0.U(5.W)
  val rs2_x0 = io.rs2_addr === 0.U(5.W)
  val rd_x0 = io.rd_addr === 0.U(5.W)
  io.rs1_data := Mux(rs1_x0,0.U(32.W),regs(io.rs1_addr))
  io.rs2_data := Mux(rs2_x0,0.U(32.W),regs(io.rs2_addr))

  when(io.rd_w_ena && !rd_x0){
    regs(io.rd_addr) := io.rd_data
  }
}
