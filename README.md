# Multi-Threaded Data Processing System

## Overview

This project implements a Multi-Threaded Data Processing System in both Java and Go. The application simulates multiple workers processing tasks concurrently from a shared queue and storing the results in a shared output resource.

The purpose of this project is to demonstrate concurrency, synchronization, thread management, error handling, and safe resource sharing using the concurrency models provided by Java and Go.

## Features

* Shared task queue
* Multiple worker threads/goroutines
* Simulated task processing delay
* Shared result storage
* Error and exception handling
* Logging of worker activity
* Safe termination of all workers
* Output saved to text files

## Java Implementation

### Compile

```bash
javac DataProcessingSystem.java
```

### Run

```bash
java DataProcessingSystem
```

### Output

The program generates:

```text
java_results.txt
```

## Go Implementation

### Run

```bash
go run main.go
```

### Build Executable

```bash
go build main.go
```

### Output

The program generates:

```text
go_results.txt
```

## Concurrency Techniques Used

### Java

* ExecutorService for thread management
* ReentrantLock for synchronization
* Shared queue protected against race conditions
* try-catch blocks for exception handling

### Go

* Goroutines for concurrent execution
* Channels for task distribution
* WaitGroup for synchronization
* Explicit error checking using if err != nil
* defer statements for resource cleanup