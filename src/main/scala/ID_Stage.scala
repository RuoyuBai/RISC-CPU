import chisel3._
import chisel3.util._
import RiscvConstants._

class ID_EX_Bundle extends Bundle{
  val pc = UInt(32.W)
  val rs1_data = UInt(32.W)
  val rs2_data = UInt(32.W)
  val imm = UInt(32.W)
  val funct3 = UInt(3.W)
  val rs1_addr = UInt(5.W)
  val rs2_addr = UInt(5.W)
  val rd_addr = UInt(5.W)
  val reg_write = Bool()
  val mem_write = Bool()
  val mem_read = Bool()
  val mem_size = UInt(3.W)
  val next_pc_sel = UInt(2.W)
  val op_a_sel = UInt(2.W)
  val op_b_sel = UInt(2.W)
  val alu_op = UInt(4.W)
}

class ID_Stage extends Module {
  val io = IO(new Bundle {
    val if_id_i = Input(new IF_ID_Bundle)
    val wb_reg_w_data = Input(UInt(32.W))
    val wb_reg_w_addr = Input(UInt(5.W))
    val wb_reg_w_ena = Input(Bool())
    val id_ex_o = Output(new ID_EX_Bundle)
  })

  val instr = io.if_id_i.instr
  val pc = io.if_id_i.pc

  val opcode = instr(6, 0)
  val rd = instr(11, 7)
  val funct3 = instr(14, 12)
  val rs1 = instr(19, 15)
  val rs2 = instr(24, 20)
  val funct7 = instr(31, 25)

  val imm = WireDefault(0.U(32.W))
  switch(opcode) {
    is(I_TYPE, LOAD, JALR) {
      imm := Cat(Fill(20, instr(31)), instr(31, 20))
    }
    is(STORE) {
      imm := Cat(Fill(20, instr(31)), instr(31, 25), instr(11, 7))
    }
    is(BRANCH) {
      imm := Cat(Fill(20, instr(31)), instr(7), instr(30, 25), instr(11, 8), 0.U(1.W))
    }
    is(JAL) {
      imm := Cat(Fill(12, instr(31)), instr(19, 12), instr(20), instr(30, 21), 0.U(1.W))
    }
    is(LUI, AUIPC) {
      imm := Cat(instr(31, 12), 0.U(12.W))
    }
  }

  val ctrl_unit = Module(new ControlUnit())
  ctrl_unit.io.opcode := opcode
  ctrl_unit.io.funct3 := funct3
  ctrl_unit.io.funct7 := funct7
  io.id_ex_o.reg_write := ctrl_unit.io.reg_write
  io.id_ex_o.mem_write := ctrl_unit.io.mem_write
  io.id_ex_o.mem_read := ctrl_unit.io.mem_read
  io.id_ex_o.mem_size := ctrl_unit.io.mem_size
  io.id_ex_o.next_pc_sel := ctrl_unit.io.next_pc_sel
  io.id_ex_o.op_a_sel := ctrl_unit.io.op_a_sel
  io.id_ex_o.op_b_sel := ctrl_unit.io.op_b_sel
  io.id_ex_o.alu_op := ctrl_unit.io.alu_op

  val reg_file = Module(new RegFile())
  reg_file.io.rs1_addr := rs1
  reg_file.io.rs2_addr := rs2
  reg_file.io.rd_addr := io.wb_reg_w_addr
  reg_file.io.rd_data := io.wb_reg_w_data
  reg_file.io.rd_w_ena := io.wb_reg_w_ena
  io.id_ex_o.rs1_data := reg_file.io.rs1_data
  io.id_ex_o.rs2_data := reg_file.io.rs2_data

  io.id_ex_o.rs1_addr := rs1
  io.id_ex_o.rs2_addr := rs2
  io.id_ex_o.rd_addr := rd
  io.id_ex_o.pc := pc
  io.id_ex_o.imm := imm
  io.id_ex_o.funct3 := funct3
}