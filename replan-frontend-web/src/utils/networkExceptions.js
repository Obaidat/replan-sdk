// Typed exceptions services throw on, instead of branching on HTTP status
// codes at every call site — mirrors Flutter's core/network/network_exceptions.dart.
// The Axios error interceptor is responsible for producing these from a
// raw Axios error.

export class AppException extends Error {
  constructor(message, { statusCode } = {}) {
    super(message);
    this.name = 'AppException';
    this.statusCode = statusCode;
  }
}

export class NetworkException extends AppException {
  constructor(message = 'No internet connection.') {
    super(message);
    this.name = 'NetworkException';
  }
}

export class UnauthorizedException extends AppException {
  constructor(message = 'Session expired. Please sign in again.') {
    super(message, { statusCode: 401 });
    this.name = 'UnauthorizedException';
  }
}

export class ServerException extends AppException {
  constructor(message = 'Something went wrong on our end.', statusCode) {
    super(message, { statusCode });
    this.name = 'ServerException';
  }
}

export class UnknownException extends AppException {
  constructor(message = 'Unexpected error occurred.', statusCode) {
    super(message, { statusCode });
    this.name = 'UnknownException';
  }
}
