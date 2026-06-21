package main

import (
	"fmt"
	"log"
	"os"
	"sync"
	"time"
)

/*
Worker goroutine.

Each worker:
1. Receives tasks from the shared channel.
2. Simulates processing.
3. Sends processed results to the results channel.
*/
func worker(
	id int,
	tasks <-chan string,
	results chan<- string,
	wg *sync.WaitGroup,
) {

	// Ensure WaitGroup counter is reduced when worker exits
	defer wg.Done()

	fmt.Printf("Worker-%d started\n", id)

	// Read tasks until channel is closed
	for task := range tasks {

		fmt.Printf(
			"Worker-%d processing %s\n",
			id,
			task,
		)

		// Simulate processing time
		time.Sleep(1 * time.Second)

		// Example processing result
		result := fmt.Sprintf(
			"Worker-%d processed -> %s",
			id,
			task,
		)

		// Send result to results channel
		results <- result
	}

	fmt.Printf("Worker-%d completed\n", id)
}

func main() {

	/*
		Buffered channels act as a thread-safe queue.

		taskChannel:
		Stores incoming tasks.

		resultChannel:
		Stores completed results.
	*/
	taskChannel := make(chan string, 20)
	resultChannel := make(chan string, 20)

	var wg sync.WaitGroup

	// Create 4 worker goroutines
	for i := 1; i <= 4; i++ {
		wg.Add(1)

		go worker(
			i,
			taskChannel,
			resultChannel,
			&wg,
		)
	}

	// Add sample tasks to the queue
	for i := 1; i <= 15; i++ {
		taskChannel <- fmt.Sprintf(
			"Task-%d",
			i,
		)
	}

	// No more tasks will be added
	close(taskChannel)

	/*
		Wait for all workers to finish.
		Then close the results channel.
	*/
	go func() {
		wg.Wait()
		close(resultChannel)
	}()

	// Store all processed results
	var finalResults []string

	for result := range resultChannel {
		finalResults = append(
			finalResults,
			result,
		)
	}

	// Create output file
	file, err := os.Create("go_results.txt")

	if err != nil {
		log.Println(
			"File creation error:",
			err,
		)
		return
	}

	// Ensure file is closed properly
	defer file.Close()

	// Write results to file
	for _, result := range finalResults {

		_, err := file.WriteString(
			result + "\n",
		)

		if err != nil {
			log.Println(
				"File write error:",
				err,
			)
		}
	}

	fmt.Println(
		"\nResults saved to go_results.txt",
	)

	// Display results on screen
	fmt.Println("\nFinal Results:")

	for _, result := range finalResults {
		fmt.Println(result)
	}
}