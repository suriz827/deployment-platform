package com.zxr.task01;

public class DeploymentCancelledException extends RuntimeException{
    public DeploymentCancelledException(String message){
        super(message);
    }
}
