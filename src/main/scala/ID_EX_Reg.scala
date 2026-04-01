import chisel3._
import chisel3.util._
import RiscvConstants._

class ID_EX_Reg extends Module {
  val io = IO(new Bundle {
    val in_bundle = Input(new ID_EX_Bundle())
    val flush_i = Input(Bool())
    val stall_i = Input(Bool())
    val out_bundle = Output(new ID_EX_Bundle())
  })

  val init_bundle = Wire(new ID_EX_Bundle())
  init_bundle.pc          := 0.U(32.W)
  init_bundle.rs1_data    := 0.U(32.W)
  init_bundle.rs2_data    := 0.U(32.W)
  init_bundle.imm         := 0.U(32.W)
  init_bundle.rs1_addr    := 0.U(5.W)
  init_bundle.rs2_addr    := 0.U(5.W)
  init_bundle.rd_addr     := 0.U(5.W)

  init_bundle.reg_write   := false.B
  init_bundle.mem_write   := false.B
  init_bundle.mem_read    := false.B

  init_bundle.mem_size    := 0.U(3.W)
  init_bundle.next_pc_sel := "b00".U(2.W)
  init_bundle.op_a_sel    := "b00".U(2.W)
  init_bundle.op_b_sel    := "b00".U(2.W)
  init_bundle.alu_op      := 0.U(4.W)
  init_bundle.funct3      := 0.U(3.W)

  val reg = RegInit(init_bundle)

  when(io.flush_i || io.stall_i) {
    reg := init_bundle
  } .otherwise {
    reg := io.in_bundle
  }

  io.out_bundle := reg
}