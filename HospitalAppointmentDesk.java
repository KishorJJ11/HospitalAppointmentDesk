import java.util.*;

public class HospitalAppointmentDesk {

    // -------------------- DATA MODELS --------------------
    static class Patient {
        int id;
        String name;

        Patient(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    static class Appointment {
        String patientId;
        int urgency;      // 1 = Emergency, 2 = Urgent, 3 = Normal
        int arrivalTime;  // 24-hour format as integer (e.g., 900 = 09:00, 915 = 09:15)

        Appointment(String patientId, int urgency, int arrivalTime) {
            this.patientId = patientId;
            this.urgency = urgency;
            this.arrivalTime = arrivalTime;
        }

        @Override
        public String toString() {
            return "(" + patientId + ", U:" + urgency + ", T:" + arrivalTime + ")";
        }
    }

    static class TimeSlot {
        int start;
        int end;

        TimeSlot(int start, int end) {
            this.start = start;
            this.end = end;
        }
    }

    // -------------------- TASK 1: LINEAR VS BINARY SEARCH --------------------
    static int linearSearch(Patient[] patients, int targetId) {
        for (int i = 0; i < patients.length; i++) {
            if (patients[i].id == targetId) {
                return i;
            }
        }
        return -1;
    }

    static int binarySearch(Patient[] patients, int targetId) {
        int low = 0, high = patients.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (patients[mid].id == targetId) {
                return mid;
            } else if (patients[mid].id < targetId) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    static void runTask1() {
        System.out.println("=== TASK 1: Linear vs Binary Search (20,000 Records, 1,000 Lookups) ===");
        int totalPatients = 20000;
        Patient[] patients = new Patient[totalPatients];
        for (int i = 0; i < totalPatients; i++) {
            patients[i] = new Patient(10001 + i, "Patient_" + (i + 1));
        }

        Random rand = new Random(42);
        int[] lookupIds = new int[1000];
        for (int i = 0; i < 1000; i++) {
            lookupIds[i] = 10001 + rand.nextInt(totalPatients);
        }

        long startLinear = System.nanoTime();
        for (int id : lookupIds) {
            linearSearch(patients, id);
        }
        long endLinear = System.nanoTime();

        long startBinary = System.nanoTime();
        for (int id : lookupIds) {
            binarySearch(patients, id);
        }
        long endBinary = System.nanoTime();

        System.out.printf("Linear Search Time : %.3f ms%n", (endLinear - startLinear) / 1_000_000.0);
        System.out.printf("Binary Search Time : %.3f ms%n%n", (endBinary - startBinary) / 1_000_000.0);
    }

    // -------------------- TASK 2: SELECTION SORT VS QUICK SORT --------------------
    static boolean comesFirst(Appointment a, Appointment b) {
        if (a.urgency != b.urgency) {
            return a.urgency < b.urgency;
        }
        return a.arrivalTime < b.arrivalTime;
    }

    static int selectionSort(Appointment[] arr) {
        int swaps = 0;
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            int bestIdx = i;
            for (int j = i + 1; j < n; j++) {
                if (comesFirst(arr[j], arr[bestIdx])) {
                    bestIdx = j;
                }
            }
            if (bestIdx != i) {
                Appointment temp = arr[i];
                arr[i] = arr[bestIdx];
                arr[bestIdx] = temp;
                swaps++;
            }
        }
        return swaps;
    }

    static int partition(Appointment[] arr, int low, int high, int[] swapCount) {
        Appointment pivot = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (comesFirst(arr[j], pivot)) {
                i++;
                Appointment temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
                swapCount[0]++;
            }
        }
        Appointment temp = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = temp;
        swapCount[0]++;
        return i + 1;
    }

    static void quickSort(Appointment[] arr, int low, int high, int[] swapCount) {
        if (low < high) {
            int p = partition(arr, low, high, swapCount);
            quickSort(arr, low, p - 1, swapCount);
            quickSort(arr, p + 1, high, swapCount);
        }
    }

    static void runTask2() {
        System.out.println("=== TASK 2: Selection Sort vs Quick Sort ===");
        Appointment[] sample = {
            new Appointment("P1", 3, 900),
            new Appointment("P2", 1, 915),
            new Appointment("P3", 2, 905),
            new Appointment("P4", 1, 900),
            new Appointment("P5", 2, 850)
        };

        Appointment[] arrForSelection = sample.clone();
        Appointment[] arrForQuick = sample.clone();

        long t1 = System.nanoTime();
        int selSwaps = selectionSort(arrForSelection);
        long t2 = System.nanoTime();

        int[] quickSwaps = {0};
        long t3 = System.nanoTime();
        quickSort(arrForQuick, 0, arrForQuick.length - 1, quickSwaps);
        long t4 = System.nanoTime();

        System.out.println("Sorted Roster  : " + Arrays.toString(arrForQuick));
        System.out.printf("Selection Sort : Swaps = %d, Time = %.4f ms%n", selSwaps, (t2 - t1) / 1_000_000.0);
        System.out.printf("Quick Sort     : Swaps = %d, Time = %.4f ms%n%n", quickSwaps[0], (t4 - t3) / 1_000_000.0);
    }

    // -------------------- TASK 3: DOUBLE-BOOKING DETECTION --------------------
    static void runTask3() {
        System.out.println("=== TASK 3: Double-Booking Detection (HashSet) ===");
        HashSet<String> bookedSlots = new HashSet<>();

        String[][] bookings = {
            {"P101", "10:00"},
            {"P102", "10:00"},
            {"P101", "10:30"},
            {"P101", "10:00"} // Duplicate
        };

        for (String[] b : bookings) {
            String key = b[0] + "-" + b[1];
            if (bookedSlots.contains(key)) {
                System.out.println("REJECTED (Double-booking): Patient " + b[0] + " at " + b[1]);
            } else {
                bookedSlots.add(key);
                System.out.println("CONFIRMED: Patient " + b[0] + " at " + b[1]);
            }
        }
        System.out.println();
    }

    // -------------------- TASK 4: QUEUE & STACK FROM SCRATCH --------------------
    static class WalkInQueue {
        private String[] arr;
        private int front, rear, capacity;

        WalkInQueue(int size) {
            capacity = size;
            arr = new String[size];
            front = 0;
            rear = -1;
        }

        void enqueue(String token) {
            if (rear == capacity - 1) {
                System.out.println("Queue Overflow");
                return;
            }
            arr[++rear] = token;
        }

        String dequeue() {
            if (front > rear) {
                return "Queue Empty";
            }
            return arr[front++];
        }
    }

    static class RecentHistoryStack {
        private String[] arr;
        private int top, capacity;

        RecentHistoryStack(int size) {
            capacity = size;
            arr = new String[size];
            top = -1;
        }

        void push(String patientId) {
            if (top == capacity - 1) {
                System.out.println("Stack Overflow");
                return;
            }
            arr[++top] = patientId;
        }

        String pop() {
            if (top == -1) {
                return "History Empty";
            }
            return arr[top--];
        }

        String peek() {
            return (top == -1) ? "None" : arr[top];
        }
    }

    static void runTask4() {
        System.out.println("=== TASK 4: Walk-in Queue & Recent History Stack ===");
        WalkInQueue queue = new WalkInQueue(10);
        queue.enqueue("Token-1 (Arun)");
        queue.enqueue("Token-2 (Divya)");
        queue.enqueue("Token-3 (Karthik)");
        System.out.println("Next Walk-in Called : " + queue.dequeue());
        System.out.println("Next Walk-in Called : " + queue.dequeue());

        RecentHistoryStack history = new RecentHistoryStack(10);
        history.push("P101");
        history.push("P204");
        history.push("P309");
        System.out.println("Most Recently Viewed: " + history.peek());
        System.out.println("Going Back From     : " + history.pop());
        System.out.println("Now Viewing         : " + history.peek());
        System.out.println();
    }

    // -------------------- TASK 5: MAX APPOINTMENTS (DP VS GREEDY) --------------------
    static int findLastNonOverlapping(TimeSlot[] slots, int index) {
        int low = 0, high = index - 1, ans = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (slots[mid].end <= slots[index].start) {
                ans = mid;
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return ans;
    }

    static int maxAppointmentsDP(TimeSlot[] slots) {
        Arrays.sort(slots, Comparator.comparingInt(s -> s.end));
        int n = slots.length;
        int[] dp = new int[n];
        dp[0] = 1;

        for (int i = 1; i < n; i++) {
            int take = 1;
            int prev = findLastNonOverlapping(slots, i);
            if (prev != -1) {
                take += dp[prev];
            }
            int skip = dp[i - 1];
            dp[i] = Math.max(take, skip);
        }
        return dp[n - 1];
    }

    static int maxAppointmentsGreedy(TimeSlot[] slots) {
        Arrays.sort(slots, Comparator.comparingInt(s -> s.end));
        int count = 1;
        int lastEnd = slots[0].end;
        for (int i = 1; i < slots.length; i++) {
            if (slots[i].start >= lastEnd) {
                count++;
                lastEnd = slots[i].end;
            }
        }
        return count;
    }

    static void runTask5() {
        System.out.println("=== TASK 5: Max Appointments in a Shift (DP vs Greedy) ===");
        TimeSlot[] slots = {
            new TimeSlot(900, 1000),
            new TimeSlot(930, 1030),
            new TimeSlot(1000, 1100),
            new TimeSlot(1030, 1130),
            new TimeSlot(1100, 1200)
        };

        System.out.println("Max Appointments (DP)     : " + maxAppointmentsDP(slots.clone()));
        System.out.println("Max Appointments (Greedy) : " + maxAppointmentsGreedy(slots.clone()));
    }

    public static void main(String[] args) {
        runTask1();
        runTask2();
        runTask3();
        runTask4();
        runTask5();
    }
}