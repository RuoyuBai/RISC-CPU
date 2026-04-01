import chisel3._
import chisel3.util._
import RiscvConstants._

class MemAccessControl extends Module {
  val io = IO(new Bundle{
    val mem_size = Input(UInt(3.W))
    val addr = Input(UInt(32.W))
    val read_data = Input(UInt(32.W))
    val b_ena = Output(UInt(4.W))
    val for_read_data = Output(UInt(32.W))
  })

  io.b_ena := "b0000".U(4.W)
  io.for_read_data := 0.U(32.W)

  switch(io.mem_size){
    is("b000".U(3.W)){
      switch(io.addr(1,0)){
        is("b00".U(2.W)){
          io.b_ena := "b0001".U(4.W)
          io.for_read_data := io.read_data(7,0).asSInt.pad(32).asUInt
        }
        is("b01".U(2.W)){
          io.b_ena := "b0010".U(4.W)
          io.for_read_data := io.read_data(15,8).asSInt.pad(32).asUInt
        }
        is("b10".U(2.W)){
          io.b_ena := "b0100".U(4.W)
          io.for_read_data := io.read_data(23,16).asSInt.pad(32).asUInt
        }
        is("b11".U(2.W)){
          io.b_ena := "b1000".U(4.W)
          io.for_read_data := io.read_data(31,24).asSInt.pad(32).asUInt
        }
      }
    }
    is("b001".U(3.W)){
      switch(io.addr(1)){
        is(false.B){
          io.b_ena := "b0011".U(4.W)
          io.for_read_data := io.read_data(15,0).asSInt.pad(32).asUInt
        }
        is(true.B){
          io.b_ena := "b1100".U(4.W)
          io.for_read_data := io.read_data(31,16).asSInt.pad(32).asUInt
        }
      }
    }
    is("b010".U(3.W)){
      io.b_ena := "b1111".U(4.W)
      io.for_read_data := io.read_data
    }
    is("b100".U(3.W)){
      switch(io.addr(1,0)){
        is("b00".U(2.W)){
          io.b_ena := "b0001".U(4.W)
          io.for_read_data := io.read_data(7,0).pad(32)
        }
        is("b01".U(2.W)){
          io.b_ena := "b0010".U(4.W)
          io.for_read_data := io.read_data(15,8).pad(32)
        }
        is("b10".U(2.W)){
          io.b_ena := "b0100".U(4.W)
          io.for_read_data := io.read_data(23,16).pad(32)
        }
        is("b11".U(2.W)){
          io.b_ena := "b1000".U(4.W)
          io.for_read_data := io.read_data(31,24).pad(32)
        }
      }
    }
    is("b101".U(3.W)){
      switch(io.addr(1)){
        is(false.B){
          io.b_ena := "b0011".U(4.W)
          io.for_read_data := io.read_data(15,0).pad(32)
        }
        is(true.B){
          io.b_ena := "b1100".U(4.W)
          io.for_read_data := io.read_data(31,16).pad(32)
        }
      }
    }
  }
}
