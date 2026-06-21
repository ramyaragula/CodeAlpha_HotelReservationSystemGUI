import javax.swing.*;
 import javax.swing.table.DefaultTableModel;
 import java.awt.*;
 import java.awt.event.*;
 import java.io.*;
 import java.util.ArrayList;
 class Room{
    int roomNumber;
    String category;
    boolean isBooked;
    Room(int roomNumber, String category){
        this.roomNumber= roomNumber;
        this.category= category;
        this.isBooked = false;
    }
 } class Booking{
    String customerName;
    int roomNumber;
    String category;
    double amount;
    Booking(String customerName, int roomNumber, String category, double amount){
        this.customerName = customerName;
        this.roomNumber= roomNumber;
        this.category=category;
        this.amount=amount;

    } 
    @Override
    public String toString(){
        return customerName + "," + roomNumber + "," + category + "," + amount;
    }
 }
 public class HotelReservationSystemGUI extends JFrame{
    ArrayList<Room> rooms = new ArrayList<>();
        ArrayList<Booking> bookings = new ArrayList<>();

        JTable table;
        DefaultTableModel model;
        JTextField nameField;
        JTextField roomField;
         public HotelReservationSystemGUI(){
            setTitle("Hotel Reservation System");
            setSize(750,500);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            addRooms();
            loadBookings();

            JLabel heading = new JLabel("HOTEL RESERVATION SYSTEM");
            heading.setFont(new Font("Arial",Font.BOLD,24));
            heading.setHorizontalAlignment(SwingConstants.CENTER);
            model= new DefaultTableModel();
            model.addColumn("Room NO");
            model.addColumn("Category");
            model.addColumn("Status");

            table = new JTable(model);
            JScrollPane scrollPane = new JScrollPane(table);
            add(scrollPane,BorderLayout.CENTER);

            loadRoomData();
            JPanel formPanel = new JPanel();
            formPanel.add(new JLabel("Customer Name:"));

            nameField = new JTextField(10);
            formPanel.add(nameField);
            formPanel.add(new JLabel("Room Number: "));

            roomField = new JTextField(10);
            formPanel.add(roomField);

             JButton bookButton = new JButton("Book Room");
             JButton cancelButton = new JButton("Cancel Room");
             JButton viewButton = new JButton("view Rooms");
             JButton refreshButton = new JButton("Refresh");

             JPanel buttonPanel = new JPanel();
             buttonPanel.add(bookButton);
             buttonPanel.add(cancelButton);
             buttonPanel.add(viewButton);
             buttonPanel.add(refreshButton);

              setLayout(new BorderLayout());
              add(heading,BorderLayout.NORTH);
              add(scrollPane, BorderLayout.CENTER);
             

              JPanel southPanel = new JPanel(new BorderLayout());
              southPanel.add(formPanel, BorderLayout.CENTER);
              southPanel.add(buttonPanel,BorderLayout.SOUTH);
              add(southPanel,BorderLayout.SOUTH);
              bookButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e){
                    bookRoom();
                
                }
              } );
              cancelButton.addActionListener(new ActionListener(){
                                @Override
                public void actionPerformed(ActionEvent e){
                    cancelBooking();
                

              } 
            });
            viewButton.addActionListener(new ActionListener(){
                @Override
                public void actionPerformed(ActionEvent e){
                    viewBookings();
                }
            });
            setVisible(true);
          }
          void addRooms(){
            rooms.add(new Room(101,"Standard"));
            rooms.add(new Room(102,"Standard"));
            rooms.add(new Room(201,"Delux"));
            rooms.add(new Room(202,"Delux"));

            rooms.add(new Room(301,"Suite"));
            rooms.add(new Room(302,"Suite"));
          }
          void loadRoomData() {
            model.setRowCount(0);
            for(Room room: rooms){
                String status = room.isBooked? "Booked" : "Available";
            
            model.addRow(new Object[]{
                room.roomNumber,
                room.category,
                status
            });
        }

 } void bookRoom(){
            String name = nameField.getText();
            String roomText = roomField.getText();
            if(name.isEmpty()|| roomText.isEmpty()){
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return;
            }
            int roomNo = Integer.parseInt(roomText);
            for(Room room : rooms){
                if(room.roomNumber == roomNo){
                    if(room.isBooked){
                        JOptionPane.showMessageDialog(this,"Room Already Booked!");
                        return;
                    }double amount = getPrice(room.category);
                    int option = JOptionPane.showConfirmDialog(this,"Room Price : " + amount + "\nProceed Payment?","payment", JOptionPane.YES_NO_OPTION);

                    if(option == JOptionPane.YES_OPTION){
                        room.isBooked = true;
                        Booking booking = new Booking(name,room.roomNumber,room.category,amount);
                        bookings.add(booking);
                        saveBookings();
                        JOptionPane.showMessageDialog(this,"Room Booked Successfully!");
                        loadRoomData();
                        nameField.setText("");
                        roomField.setText("");

                    }return;

                }
            } JOptionPane.showMessageDialog(this,"Invalid Room Number!");
        } double getPrice(String category){
            switch(category){
                case "Standard": 
                return 2000;
                case "Delux":
                    return 4000;
                    case "Suite":
                        return 7000;
                        default: 
                        return 0;


                    
            }
        } void cancelBooking(){
            String roomText = roomField.getText();
            if(roomText.isEmpty()){
                JOptionPane.showMessageDialog(this,"Enter Room Number!");
                return;
            }
         int roomNo = Integer.parseInt(roomText);
         for(int i=0; i<bookings.size(); i++){

         Booking booking = bookings.get(i);
             if(booking.roomNumber == roomNo){
                bookings.remove(booking);
                for(Room room : rooms){
                    if(room.roomNumber == roomNo){
                        room.isBooked=false;

                    }
                }
                saveBookings();
                JOptionPane.showMessageDialog(this,"Booking Cancelled!");
                loadRoomData();
                return;

            }
        }
        JOptionPane.showMessageDialog(this,"Booking Not Found!");
        

    } void viewBookings(){
        if(bookings.isEmpty()){
                    JOptionPane.showMessageDialog(this, "No Booking Found!");
                    return;


        }
    
      StringBuilder details = new StringBuilder();
      for(Booking booking : bookings){
        details.append("Customer: ").append(booking.customerName).append("\n");
        details.append("Room No: ").append(booking.roomNumber).append("\n");
        details.append("Category: ").append(booking.category).append("\n");
        details.append("Amount Paid: ").append(booking.amount).append("\n");
      
        details.append("---------------------\n");
      }
      JTextArea area = new JTextArea(details.toString());
      area.setEditable(false);
      JOptionPane.showMessageDialog(this, new JScrollPane(area),"Booking Details", JOptionPane.INFORMATION_MESSAGE);
    }
    void saveBookings()
{
   try{
    FileWriter writer = new FileWriter("bookings.txt");
    for(Booking booking : bookings){
        writer.write(booking.toString()+ "\n");

    } writer.close();


   }catch(IOException e){
    JOptionPane.showMessageDialog(this,"Error Saaving File!");

   }
}
void loadBookings(){
    try{
        File file = new File("bookings.txt");
        if(!file.exists()){
            return;
        }
        BufferedReader reader =  new BufferedReader(new FileReader(file));
        String line;
        while((line= reader.readLine()) != null){
            String [] data = line.split(",");
            String name = data[0];
            int roomNo= Integer.parseInt(data[1]);
            String category = data[2];
            double amount = Double.parseDouble(data[3]);
            Booking booking = new Booking ( name, roomNo,category,amount);
            bookings.add(booking);
            for(Room room: rooms){
                if(room.roomNumber == roomNo){
                    room.isBooked = true;
                }
            }

        } reader.close();

    } catch(Exception e){
        JOptionPane.showMessageDialog(this,"Error Loading Bookings!");
    }
    
} 
        public static void main(String[] args){
            new HotelReservationSystemGUI();
      }
}
