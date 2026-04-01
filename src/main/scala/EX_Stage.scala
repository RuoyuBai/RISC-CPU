import chisel3._
import chisel3.util._
import RiscvConstants._

class EX_MEM_Bundle extends Bundle {
  val alu_result  = UInt(32.W)
  val store_data  = UInt(32.W)
  val rd_addr     = UInt(5.W)
  val reg_write   = Bool()
  val mem_write   = Bool()
  val mem_read    = Bool()
  val mem_size    = UInt(3.W)
}

class EX_Stage extends Module {
  val io = IO(new Bundle {
    val id_ex_i = Input(new ID_EX_Bundle)
    val forward_a_sel = Input(UInt(2.W))
    val forward_b_sel = Input(UInt(2.W))
    val forward_mem_data = Input(UInt(32.W))
    val forward_wb_data = Input(UInt(32.W))
    val jump_taken = Output(Bool())
    val jump_addr = Output(UInt(32.W))
    val ex_mem_o = Output(new EX_MEM_Bundle)
  })

  val bundle_i = io.id_ex_i

  val forwarded_rs1 = WireDefault(0.U(32.W))
  switch(io.forward_a_sel) {
    is("b00".U(2.W)) { forwarded_rs1 := bundle_i.rs1_data }
    is("b01".U(2.W)) { forwarded_rs1 := io.forward_mem_data }
    is("b10".U(2.W)) { forwarded_rs1 := io.forward_wb_data }
  }

  val forwarded_rs2 = WireDefault(0.U(32.W))
  switch(io.forward_b_sel) {
    is("b00".U(2.W)) { forwarded_rs2 := bundle_i.rs2_data }
    is("b01".U(2.W)) { forwarded_rs2 := io.forward_mem_data }
    is("b10".U(2.W)) { forwarded_rs2 := io.forward_wb_data }
  }

  val alu_operand_a = WireDefault(0.U(32.W))
  val alu_operand_b = WireDefault(0.U(32.W))

  switch(bundle_i.op_a_sel) {
    is("b00".U(2.W)) { alu_operand_a := forwarded_rs1 }
    is("b01".U(2.W)) { alu_operand_a := bundle_i.pc }
    is("b10".U(2.W)) { alu_operand_a := 0.U(32.W) }
  }

  switch(bundle_i.op_b_sel) {
    is("b00".U(2.W)) { alu_operand_b := forwarded_rs2 }
    is("b01".U(2.W)) { alu_operand_b := bundle_i.imm }
  }

  val alu = Module(new ALU())
  alu.io.alu_op    := bundle_i.alu_op
  alu.io.operand_a := alu_operand_a
  alu.io.operand_b := alu_operand_b
  val alu_result = alu.io.result

  val branch_taken = WireDefault(false.B)
  when(bundle_i.next_pc_sel === "b01".U(2.W)) {
    switch(bundle_i.funct3) {
      is("b000".U(3.W)) { branch_taken := (alu_result === 0.U(32.W)) }
      is("b001".U(3.W)) { branch_taken := (alu_result =/= 0.U(32.W)) }
      is("b100".U(3.W)) { branch_taken := (alu_result(0) === true.B) }
      is("b101".U(3.W)) { branch_taken := (alu_result(0) === false.B) }
      is("b110".U(3.W)) { branch_taken := (alu_result(0) === true.B) }
      is("b111".U(3.W)) { branch_taken := (alu_result(0) === false.B) }
    }
  }

  io.jump_taken := false.B
  io.jump_addr  := 0.U(32.W)

  switch(bundle_i.next_pc_sel) {
    is("b01".U(2.W)) {
      io.jump_taken := branch_taken
      io.jump_addr  := bundle_i.pc + bundle_i.imm
    }
    is("b10".U(2.W)) {
      io.jump_taken := true.B
      io.jump_addr  := bundle_i.pc + bundle_i.imm
    }
    is("b11".U(2.W)) {
      io.jump_taken := true.B
      io.jump_addr  := (forwarded_rs1 + bundle_i.imm) & "hfffffffe".U(32.W)
    }
  }

  io.ex_mem_o.alu_result := Mux(
    bundle_i.next_pc_sel =/= "b00".U(2.W),
    bundle_i.pc + 4.U(32.W),
    alu_result
  )
  io.ex_mem_o.store_data := forwarded_rs2
  io.ex_mem_o.rd_addr    := bundle_i.rd_addr
  io.ex_mem_o.reg_write  := bundle_i.reg_write
  io.ex_mem_o.mem_write  := bundle_i.mem_write
  io.ex_mem_o.mem_read   := bundle_i.mem_read
  io.ex_mem_o.mem_size   := bundle_i.mem_size
}
