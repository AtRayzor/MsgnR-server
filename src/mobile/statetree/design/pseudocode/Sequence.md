
```text
class Sequence:
    children: List[Node]
    currentIndex: Int
    lastRunningIndex: Int?
    
    function tick() -> Status:
        stoppingIndex := children.length
                
        while currentIndex < stoppingIndex
            switch (children[currentIndex]):
                case RUNNING:
                    return RUNNING
                case FAILURE:
                    lastRunning := null
                    currentIndex := 0
                    return FAILURE
                case SUCCESS:
                    currentIndex++
                       
        currentIndex := 0
       
         return SUCCESS
```

```text
class Selector:
    children: List[Node]
    currentIndex: Int
    lastRunningIndex: Int?
    
    function tick(context: TickContext) -> Status:
        while currentIndex < stoppingIndex:
            switch (children[currentIndex]):
                case RUNNING:
                    lastRunning := currentIndex
                    return RUNNING
                case SUCCESS:
                    lastRunning := null
                    currentIndex := 0
                    return FAILURE
                case FAILURE:
                    currentIndex++
                
        currentIndex := 0
        lastRunningIndex = null
        return 
```

```text
class ReactiveSequence:
    children: List[Node]
    currentIndex: Int
    lastRunningIndex: Int?
    status: Status?
    
    function tick() -> Status:
        stoppingIndex := children.length
                
        while currentIndex < stoppingIndex
            switch (children[currentIndex]):
                case RUNNING:
                    status := RUNNING
                  
                    return status
                case FAILURE:
                    currentIndex := 0
                    return FAILURE
                case SUCCESS:
                    currentIndex++
                       
        currentIndex := 0
       
         return SUCCESS
         
    function halt(): -> Void:
        if 
    
        foreach child in children:
            child.halt()     
```

```text
class Selector:
    children: List[Node]
    currentIndex: Int
    lastRunningIndex: Int?
    
    function tick(context: TickContext) -> Status:
        while currentIndex < stoppingIndex:
            switch (children[currentIndex]):
                case RUNNING:
                    lastRunning := currentIndex
                    return RUNNING
                case SUCCESS:
                    lastRunning := null
                    currentIndex := 0
                    return FAILURE
                case FAILURE:
                    currentIndex++
                
        currentIndex := 0
        lastRunningIndex = null
        return 
```
