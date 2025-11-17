package com.kobil.ssms.kernel.logic.logic;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * this monad models a result or a failure. 
 * In case of a failure, an error code and an error message is provided.
 * 
 * @author Marcus Lippert
 *
 * @param <T>
 */
public class Failable<T> implements Functor<T, Failable<?>>{

	T value;
	Failure failure;
	
	private Failable(T value) {
		this.value = value;
	}
	
	private Failable(Failure error) {
		this.failure = error;
	}
	
	public boolean failed() {
		return failure != null;
	}
	
	public T get() {
		return value;
	}
	
	public Failure error() {
		return failure;
	}
	
	public T orElse(Supplier<T> other ) {
		if (failed()) {
			return other.get();
		} else {
			return value;
		}
	}
	
	public T orThrow(Function<Failure, RuntimeException> e) {
		if (failed()) {
			throw (e.apply(failure));
		} else {
			return value;
		}
	}
	
	public Optional<T> toOptionalHandlingError(Consumer<Failure> c) {
		if(failed()) {
			c.accept(failure);
			return Optional.empty();
		} else {
			return Optional.of(value);
		}
	}
	
	@Override
	public <R> Failable<R> map(Function<T, R> f) {
		if (failed()) {
			return new Failable<>(failure);
		} else {
			return new Failable<>(f.apply(value));
		}
	}
	
	
	public <R> Failable<R> flatMap(Function<T, Failable<R>> f) {
		if (failed()) {
			return Failable.failed(failure);
		} else {
			return f.apply(value);
		}
	}

	public static class Failure {
		private KobilErrorCode code;
		private String message;
		
		private Failure(KobilErrorCode code, String message) {
			this.code = code;
			this.message = message;
		}

		private Failure(String message) {
			this.message = message;
		}
		
		public String getMessage() {
			return message;
		}
		
		public KobilErrorCode getErrorCode() {
			return code;
		}
		
		public static Failure was(KobilErrorCode code, String message) {
			return new Failure(code, message);
		}

		public static Failure was(String message) {
			return new Failure(message);
		}
	}

	public static <T> Failable<T> of(T value) {
		return new Failable<>(value);
	}
	
	public static <T> Failable<T> failed(Failure failure) {
		return new Failable<>(failure);
	}
}
