import chisel3._
import chisel3.util._
import RiscvConstants._

class ControlUnit extends Module {
  val io = IO(new Bundle{
    val opcode = Input(UInt(7.W))
    val funct3 = Input(UInt(3.W))
    val funct7 = Input(UInt(7.W))

    val reg_write   = Output(Bool())
    val mem_write   = Output(Bool())
    val mem_read    = Output(Bool())
    val next_pc_sel = Output(UInt(2.W))
    val op_a_sel    = Output(UInt(2.W))
    val op_b_sel    = Output(UInt(2.W))
    val alu_op      = Output(UInt(4.W))
    val mem_size    = Output(UInt(3.W))
  })

  io.reg_write   := false.B
  io.mem_write   := false.B
  io.mem_read    := false.B
  io.next_pc_sel := "b00".U(2.W)  //PC+4
  io.op_a_sel    := "b00".U(2.W)
  io.op_b_sel    := "b00".U(2.W)
  io.alu_op      := ALU_ADD
  io.mem_size    := "b010".U(3.W)  //1 word

  switch(io.opcode){
    is(R_TYPE){
      io.reg_write := true.B
      io.op_a_sel := "b00".U(2.W)  //register 1
      io.op_b_sel := "b00".U(2.W)  //register 2
      switch(io.funct3){
        is("b000".U(3.W)){io.alu_op := Mux(io.funct7(5),ALU_SUB,ALU_ADD)}
        is("b001".U(3.W)){io.alu_op := ALU_SLL}
        is("b010".U(3.W)){io.alu_op := ALU_SLT}
        is("b011".U(3.W)){io.alu_op := ALU_SLTU}
        is("b100".U(3.W)){io.alu_op := ALU_XOR}
        is("b101".U(3.W)){io.alu_op := Mux(io.funct7(5),ALU_SRA,ALU_SRL)}
        is("b110".U(3.W)){io.alu_op := ALU_OR}
        is("b111".U(3.W)){io.alu_op := ALU_AND}
      }
    }

    is(I_TYPE){
      io.reg_write := true.B
      io.op_a_sel := "b00".U(2.W)  //register 1
      io.op_b_sel := "b01".U(2.W)  //imm
      switch(io.funct3){
        is("b000".U(3.W)){io.alu_op := ALU_ADD}
        is("b001".U(3.W)){io.alu_op := ALU_SLL}
        is("b010".U(3.W)){io.alu_op := ALU_SLT}
        is("b011".U(3.W)){io.alu_op := ALU_SLTU}
        is("b100".U(3.W)){io.alu_op := ALU_XOR}
        is("b101".U(3.W)){io.alu_op := Mux(io.funct7(5),ALU_SRA,ALU_SRL)}
        is("b110".U(3.W)){io.alu_op := ALU_OR}
        is("b111".U(3.W)){io.alu_op := ALU_AND}
      }
    }

    is(LOAD){
      io.reg_write := true.B
      io.mem_read := true.B
      io.op_a_sel := "b00".U(2.W)  //register 1
      io.op_b_sel := "b01".U(2.W)  //imm
      io.mem_size := io.funct3
    }

    is(STORE){
      io.mem_write := true.B
      io.op_a_sel := "b00".U(2.W)  //register 1
      io.op_b_sel := "b01".U(2.W)  //imm
      io.mem_size := io.funct3
    }

    is(BRANCH){
      io.next_pc_sel := "b01".U(2.W)  //PC+imm
      io.op_a_sel := "b00".U(2.W)  //register 1
      io.op_b_sel := "b00".U(2.W)  //register 2
      switch(io.funct3){
        is("b000".U(3.W)){io.alu_op := ALU_SUB}
        is("b001".U(3.W)){io.alu_op := ALU_SUB}
        is("b100".U(3.W)){io.alu_op := ALU_SLT}
        is("b101".U(3.W)){io.alu_op := ALU_SLT}
        is("b110".U(3.W)){io.alu_op := ALU_SLTU}
        is("b111".U(3.W)){io.alu_op := ALU_SLTU}
      }
    }

    is(JAL){
      io.reg_write := true.B
      io.next_pc_sel := "b10".U(2.W)  //for JAL,PC+imm
      io.op_a_sel := "b01".U(2.W)  //PC
      io.op_b_sel := "b01".U(2.W)  //imm
      io.alu_op := ALU_ADD
    }

    is(JALR){
      io.reg_write := true.B
      io.next_pc_sel := "b11".U(2.W)  //PC=rs1+imm
      io.op_a_sel := "b00".U(2.W)  //register 1
      io.op_b_sel := "b01".U(2.W)  //imm
      io.alu_op := ALU_ADD
    }

    is(LUI){
      io.reg_write := true.B
      io.op_a_sel := "b10".U(2.W)  //0
      io.op_b_sel := "b01".U(2.W)  //imm
      io.alu_op := ALU_ADD
    }

    is(AUIPC){
      io.reg_write := true.B
      io.op_a_sel := "b01".U(2.W)  //PC
      io.op_b_sel := "b01".U(2.W)  //imm
      io.alu_op := ALU_ADD
    }
  }
}
